package com.leon.timeapp.service.impl;

import com.leon.timeapp.buffer.service.ConnectionMonitor;
import com.leon.timeapp.repository.TimeStoreRepository;
import com.leon.timeapp.buffer.service.BufferService;
import com.leon.timeapp.service.DbWriterService;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;


@Service
public class DbWriterServiceImpl implements DbWriterService {

    private final TimeStoreRepository repository;
    private final BufferService buffer;
    private final Logger log = LoggerFactory.getLogger(DbWriterServiceImpl.class);
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final ConnectionMonitor connectionMonitor;


    // Простой счетчик для мониторинга
    private final AtomicInteger pendingWrites = new AtomicInteger(0);

    public DbWriterServiceImpl(
            TimeStoreRepository repository,
            BufferService buffer, ConnectionMonitor connectionMonitor
    ) {
        this.repository = repository;
        this.buffer = buffer;
        this.connectionMonitor = connectionMonitor;
    }

    @Override
    public void write(Instant time) {
        pendingWrites.incrementAndGet();

        try {
            if (!connectionMonitor.isDbAvailable()) {
                buffer.add(time);
                return;
            }

            CompletableFuture
                    .runAsync(() -> repository.append(time), executor)
                    .orTimeout(2, TimeUnit.SECONDS)
                    .join();

            log.debug("✅ Успешно записано: {}", time);

        } catch (Exception e) {
            Throwable cause = e.getCause() != null ? e.getCause() : e;
            log.warn("❌ Ошибка записи {}: {}. Пишем в H2",
                    time, cause.getMessage());

            buffer.add(time);

            connectionMonitor.setDbAvailable(false);
        } finally {
            pendingWrites.decrementAndGet();
        }
    }

    @Override
    public int getPendingWrites() {
        return pendingWrites.get();
    }

    @PreDestroy
    public void shutdown() {
        executor.shutdown();
    }
}
