package com.leon.timeapp.service;

import java.time.Instant;

public interface DbWriterService {

    void write(Instant time);

    // Метод для мониторинга
    int getPendingWrites();
}
