package com.leon.timeapp.buffer.service.impl;

import com.leon.timeapp.buffer.service.BufferService;
import com.leon.timeapp.buffer.service.ConnectionMonitor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;


@Service
public class ConnectionMonitorImpl implements ConnectionMonitor {

    private final DataSource postgresDataSource;
    private final Logger log = LoggerFactory.getLogger(ConnectionMonitorImpl.class);
    private final BufferService bufferService;

    private volatile boolean dbAvailable = true;

    @Override
    public void setDbAvailable(boolean dbAvailable) {
        this.dbAvailable = dbAvailable;
    }

    public ConnectionMonitorImpl(
            @Qualifier("postgresDataSource") DataSource postgresDataSource,
            BufferService bufferService
    ) {
        this.postgresDataSource = postgresDataSource;
        this.bufferService = bufferService;
    }

    @Override
    public boolean isDbAvailable() {
        return dbAvailable;
    }

    @Scheduled(fixedDelay = 5000)
    public void checkDatabase() {

        boolean previous = dbAvailable;

        try (Connection conn = postgresDataSource.getConnection()) {
            dbAvailable = conn.isValid(1); // короткая проверка
        } catch (Exception ex) {
            dbAvailable = false;
            log.error("❌ Ошибка проверки PostgreSQL: {}", ex.getMessage());
        }

        if (!previous && dbAvailable) {
            log.info("✅ PostgreSQL снова доступен! Перекладываю буфер...");
            bufferService.flushBuffer();
        }
    }
}
