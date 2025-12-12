package com.leon.timeapp.buffer.service;

import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

public interface BufferService {
    void add(Instant time);

    Instant poll();

    boolean isEmpty();

    long count();

    @Transactional
    void flushBuffer();

    @Transactional
    void addToFront(Instant time);
}
