package com.leon.timeapp.service.impl;

import com.leon.timeapp.service.DbWriterService;
import com.leon.timeapp.service.TimeProducerService;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;


@Service
public class TimeProducerServiceImpl implements TimeProducerService {

    private final DbWriterService writerService;

    public TimeProducerServiceImpl(
            DbWriterService writerService
    ) {
        this.writerService = writerService;
    }

    /*
    *PostConstruct позволяет писать текущее время в базу сразу при запуске приложения, передавая его в DbWriterService
    */
    @PostConstruct
    public void start() {
        Executors.newSingleThreadScheduledExecutor()
                .scheduleAtFixedRate(() ->
                                writerService.write(Instant.now()),
                        0, 1, TimeUnit.SECONDS);
    }
}