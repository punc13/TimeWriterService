package com.leon.timeapp.service.impl;

import com.leon.timeapp.buffer.service.BufferService;
import com.leon.timeapp.buffer.service.ConnectionMonitor;
import com.leon.timeapp.repository.TimeStoreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessException;

import java.time.Instant;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DbWriterServiceImplTest {

    @Mock
    private TimeStoreRepository repository;

    @Mock
    private BufferService buffer;

    @InjectMocks
    private DbWriterServiceImpl dbWriterService;

    @Mock
    private ConnectionMonitor connectionMonitor;

    @BeforeEach
    void setUp() {
        dbWriterService = new DbWriterServiceImpl(repository, buffer, connectionMonitor);
    }


    @Test
    void testWrite_WhenDbAvailable_WritesToPostgres() {
        Instant now = Instant.now();
        when(connectionMonitor.isDbAvailable()).thenReturn(true);

        dbWriterService.write(now);

        verify(repository, timeout(500)).append(now);
        verify(buffer, never()).add(any());
        verify(connectionMonitor, never()).setDbAvailable(false);
    }


    @Test
    void testWrite_WhenDbNotAvailable_WritesToBufferOnly() {
        Instant now = Instant.now();
        when(connectionMonitor.isDbAvailable()).thenReturn(false);

        dbWriterService.write(now);

        verify(buffer).add(now);
        verify(repository, never()).append(any());
        verify(connectionMonitor, never()).setDbAvailable(false);
    }


    @Test
    void testWrite_WhenDbThrowsException_WritesToBufferAndDisablesDb() {
        Instant now = Instant.now();
        when(connectionMonitor.isDbAvailable()).thenReturn(true);
        doThrow(new RuntimeException("DB error")).when(repository).append(any());

        dbWriterService.write(now);

        verify(buffer).add(now);
        verify(connectionMonitor).setDbAvailable(false);
    }


    @Test
    void testPendingWrites_CounterIsIncrementedAndDecremented() {
        Instant now = Instant.now();
        when(connectionMonitor.isDbAvailable()).thenReturn(false);

        int before = dbWriterService.getPendingWrites();

        dbWriterService.write(now);
        int after = dbWriterService.getPendingWrites();

        assertEquals(before, after, "pendingWrites must return to previous value");
    }


    @Test
    void testWrite_WhenAppendTimesOut_WritesToBufferAndDisablesDb() {
        Instant now = Instant.now();
        when(connectionMonitor.isDbAvailable()).thenReturn(true);

        doAnswer(invocation -> {
            Thread.sleep(3000);
            return null;
        }).when(repository).append(any());

        dbWriterService.write(now);

        verify(buffer).add(now);
        verify(connectionMonitor).setDbAvailable(false);
    }


    @Test
    void getPendingWrites_shouldReturnZeroInitially() {
        assertEquals(0, dbWriterService.getPendingWrites());
    }


    @Test
    void shutdown_shouldNotThrowException() {
        assertDoesNotThrow(() -> dbWriterService.shutdown());
    }

    @Test
    void shutdown_shouldBeCallableMultipleTimes() {
        assertDoesNotThrow(() -> {
            dbWriterService.shutdown();
            dbWriterService.shutdown();
        });
    }
}
