package com.leon.timeapp.buffer.service.impl;

import com.leon.timeapp.buffer.service.BufferService;
import com.leon.timeapp.repository.TimeStoreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConnectionMonitorImplTest {

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    @Mock
    private BufferService bufferService;

    private ConnectionMonitorImpl monitor;

    @BeforeEach
    void setup() {
        monitor = new ConnectionMonitorImpl(dataSource, bufferService);
    }

    @Test
    void testCheckDatabase_WhenDbIsAvailable_SetsDbAvailableTrue() throws Exception {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.isValid(1)).thenReturn(true);

        monitor.checkDatabase();

        assertTrue(monitor.isDbAvailable());
        verify(bufferService, never()).flushBuffer();
    }

    @Test
    void testCheckDatabase_WhenDbIsNotAvailable_SetsDbAvailableFalse() throws Exception {
        when(dataSource.getConnection()).thenThrow(new SQLException("DB down"));

        monitor.checkDatabase();

        assertFalse(monitor.isDbAvailable());
        verify(bufferService, never()).flushBuffer();
    }

    @Test
    void testCheckDatabase_WhenDbRecovers_CallsFlushBuffer() throws Exception {
        monitor.setDbAvailable(false);

        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.isValid(1)).thenReturn(true);

        monitor.checkDatabase();

        assertTrue(monitor.isDbAvailable());
        verify(bufferService).flushBuffer();
    }

    @Test
    void testCheckDatabase_WhenDbRemainsAvailable_NoFlush() throws Exception {
        monitor.setDbAvailable(true);

        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.isValid(1)).thenReturn(true);

        monitor.checkDatabase();

        assertTrue(monitor.isDbAvailable());
        verify(bufferService, never()).flushBuffer();
    }

    @Test
    void testCheckDatabase_WhenDbRemainsUnavailable_NoFlush() throws Exception {
        monitor.setDbAvailable(false);

        when(dataSource.getConnection()).thenThrow(new SQLException("Still down"));

        monitor.checkDatabase();

        assertFalse(monitor.isDbAvailable());
        verify(bufferService, never()).flushBuffer();
    }
}
