package com.leon.timeapp.buffer.service.impl;

import com.leon.timeapp.buffer.model.BufferEntry;
import com.leon.timeapp.buffer.repository.BufferRepository;
import com.leon.timeapp.buffer.service.BufferService;
import com.leon.timeapp.repository.TimeStoreRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;


@Service
public class BufferServiceImpl implements BufferService {

    private final BufferRepository repository;
    private final TimeStoreRepository timeStoreRepository;
    private final ReentrantLock bufferLock = new ReentrantLock();
    private final Logger log = LoggerFactory.getLogger(BufferServiceImpl.class);

    public BufferServiceImpl(
            BufferRepository repository,
            TimeStoreRepository timeStoreRepository
    ) {
        this.repository = repository;
        this.timeStoreRepository = timeStoreRepository;
    }

    @Override
    @Transactional("h2TransactionManager")
    public void add(Instant time) {
        BufferEntry e = new BufferEntry();
        e.setTimestamp(time);
        repository.save(e);
    }

    @Override
    @Transactional("h2TransactionManager")
    public Instant poll() {
        List<BufferEntry> batch = repository.findTop100ByOrderByIdAsc();
        if (batch.isEmpty()) return null;

        BufferEntry e = batch.get(0);
        repository.delete(e);
        return e.getTimestamp();
    }

    @Override
    public boolean isEmpty() {
        return repository.count() == 0;
    }

    @Override
    public long count() {
        return repository.count();
    }

    @Override
    @Transactional
    public void flushBuffer() {
        bufferLock.lock();
        try {
            Instant t;
            while ((t = poll()) != null) {
                try {
                    timeStoreRepository.append(t);
                    log.info("🟢 Элемент из буфера записан: {}", t);
                } catch (Exception ex) {
                    addToFront(t); // <--- возвращаем в начало
                    log.warn("❌ Ошибка записи элемента {}: {}. Будет повторно обработан позже", t, ex.getMessage());
                    throw ex;
                }
            }

            if (!isEmpty()) {
                log.info("💡 Остаток элементов в буфере: {}", count());
            }
        } finally {
            bufferLock.unlock();
        }
    }

    @Override
    @Transactional("h2TransactionManager")
    public void addToFront(Instant time) {
        Long minSeq = repository.findMinSequence();
        if (minSeq == null) minSeq = 0L;

        BufferEntry entry = new BufferEntry();
        entry.setTimestamp(time);
        entry.setSequence(minSeq - 1);
        repository.save(entry);
    }
}
