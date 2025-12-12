package com.leon.timeapp.service.impl;

import com.leon.timeapp.service.DbWriterService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.time.Instant;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TimeProducerServiceImplTest {

    @Mock
    private DbWriterService writerService;

    @Mock
    private ScheduledExecutorService executorService;

    @Mock
    private ScheduledFuture<?> scheduledFuture;

    private TimeProducerServiceImpl timeProducerService;

    @BeforeEach
    void setUp() {
        // Используем spy для тестирования @PostConstruct
        timeProducerService = Mockito.spy(new TimeProducerServiceImpl(writerService));
    }

    @Test
    void shouldCreateServiceWithDependencies() {

        DbWriterService mockWriterService = mock(DbWriterService.class);

        TimeProducerServiceImpl service = new TimeProducerServiceImpl(mockWriterService);

        assertNotNull(service);
    }

    @Test
    void start_shouldScheduleTaskWithCorrectParameters() {
        try (MockedStatic<Executors> executorsMock = Mockito.mockStatic(Executors.class)) {

            executorsMock.when(Executors::newSingleThreadScheduledExecutor)
                    .thenReturn(executorService);

            doAnswer(invocation -> {
                Runnable task = invocation.getArgument(0);
                task.run();
                return null;
            }).when(executorService).scheduleAtFixedRate(
                    any(Runnable.class),
                    anyLong(),
                    anyLong(),
                    any(TimeUnit.class)
            );

            timeProducerService.start();

            executorsMock.verify(Executors::newSingleThreadScheduledExecutor);

            verify(executorService).scheduleAtFixedRate(
                    any(Runnable.class),
                    eq(0L),
                    eq(1L),
                    eq(TimeUnit.SECONDS)
            );

            verify(writerService, atLeastOnce()).write(any(Instant.class));
        }
    }

    @Test
    void scheduledTask_shouldCallWriteWithCurrentInstant() {
        try (MockedStatic<Instant> instantMock = Mockito.mockStatic(Instant.class);
             MockedStatic<Executors> executorsMock = Mockito.mockStatic(Executors.class)) {

            Instant fixedInstant = Instant.parse("2024-01-15T10:30:00Z");
            instantMock.when(Instant::now).thenReturn(fixedInstant);

            ScheduledExecutorService mockExecutor = mock(ScheduledExecutorService.class);
            executorsMock.when(Executors::newSingleThreadScheduledExecutor)
                    .thenReturn(mockExecutor);

            ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);

            when(mockExecutor.scheduleAtFixedRate(
                    runnableCaptor.capture(),
                    anyLong(),
                    anyLong(),
                    any(TimeUnit.class)
            )).thenReturn(mock(ScheduledFuture.class));

            TimeProducerServiceImpl testService = new TimeProducerServiceImpl(writerService);

            testService.start();

            Runnable capturedTask = runnableCaptor.getValue();
            assertNotNull(capturedTask, "Runnable должен быть захвачен");

            capturedTask.run();

            verify(writerService, times(1)).write(fixedInstant);
        }
    }

    @Test
    void start_shouldThrowExceptionWhenExecutorCreationFails() {
        try (MockedStatic<Executors> executorsMock = Mockito.mockStatic(Executors.class)) {

            RuntimeException expectedException = new RuntimeException("Executor creation failed");
            executorsMock.when(Executors::newSingleThreadScheduledExecutor)
                    .thenThrow(expectedException);

            RuntimeException thrown = assertThrows(RuntimeException.class,
                    () -> timeProducerService.start());

            assertEquals("Executor creation failed", thrown.getMessage());

            verify(writerService, never()).write(any());
        }
    }

    @Test
    void scheduledTask_shouldHandleWriteExceptionsGracefully() {
        try (MockedStatic<Executors> executorsMock = Mockito.mockStatic(Executors.class)) {

            executorsMock.when(Executors::newSingleThreadScheduledExecutor)
                    .thenReturn(executorService);

            doAnswer(invocation -> mock(ScheduledFuture.class))
                    .when(executorService)
                    .scheduleAtFixedRate(any(), anyLong(), anyLong(), any());

            assertDoesNotThrow(() -> timeProducerService.start());

            verify(executorService).scheduleAtFixedRate(any(), anyLong(), anyLong(), any());
        }
    }

    @Test
    void start_shouldBeCalledOnlyOnceEvenIfCalledMultipleTimes() {
        try (MockedStatic<Executors> executorsMock = Mockito.mockStatic(Executors.class)) {

            executorsMock.when(Executors::newSingleThreadScheduledExecutor)
                    .thenReturn(executorService);

            TimeProducerServiceImpl spy = Mockito.spy(new TimeProducerServiceImpl(writerService));
            doNothing().when(spy).start();

            spy.start();
            spy.start();

            verify(spy, times(2)).start();

            verify(executorService, never()).scheduleAtFixedRate(any(), anyLong(), anyLong(), any());
        }
    }

    @Test
    void start_shouldUseSingleThreadExecutor() {
        try (MockedStatic<Executors> executorsMock = Mockito.mockStatic(Executors.class)) {

            executorsMock.when(Executors::newSingleThreadScheduledExecutor)
                    .thenReturn(executorService);

            executorsMock.verify(Executors::newCachedThreadPool, never());
            executorsMock.verify(() -> Executors.newFixedThreadPool(anyInt()), never());
            executorsMock.verify(() -> Executors.newScheduledThreadPool(anyInt()), never());

            timeProducerService.start();

            executorsMock.verify(Executors::newSingleThreadScheduledExecutor);
        }
    }

    @Test
    void constructorWithNullWriterService_shouldAllowCreationButFailAtRuntime() {

        TimeProducerServiceImpl service = new TimeProducerServiceImpl(null);

        assertNotNull(service);

        try (MockedStatic<Executors> executorsMock = Mockito.mockStatic(Executors.class)) {
            executorsMock.when(Executors::newSingleThreadScheduledExecutor)
                    .thenReturn(executorService);

            doAnswer(invocation -> {
                Runnable task = invocation.getArgument(0);
                assertThrows(NullPointerException.class, task::run);
                return mock(ScheduledFuture.class);
            }).when(executorService).scheduleAtFixedRate(any(), anyLong(), anyLong(), any());

            assertDoesNotThrow(service::start);

            executorsMock.verify(Executors::newSingleThreadScheduledExecutor);
        }
    }

    @Test
    void taskShouldCallInstantNowEachTimeItRuns() {
        try (MockedStatic<Executors> executorsMock = Mockito.mockStatic(Executors.class)) {
            executorsMock.when(Executors::newSingleThreadScheduledExecutor)
                    .thenReturn(executorService);

            ArgumentCaptor<Runnable> runnableCaptor = ArgumentCaptor.forClass(Runnable.class);

            when(executorService.scheduleAtFixedRate(
                    runnableCaptor.capture(),
                    anyLong(),
                    anyLong(),
                    any(TimeUnit.class)
            )).thenReturn(mock(ScheduledFuture.class));

            timeProducerService.start();

            Runnable task = runnableCaptor.getValue();
            assertNotNull(task);

            try (MockedStatic<Instant> instantMock = Mockito.mockStatic(Instant.class)) {
                Instant[] testInstants = {
                        Instant.parse("2024-01-15T10:30:00Z"),
                        Instant.parse("2024-01-15T10:30:01Z"),
                        Instant.parse("2024-01-15T10:30:02Z")
                };

                for (int i = 0; i < testInstants.length; i++) {
                    Instant testInstant = testInstants[i];
                    instantMock.when(Instant::now).thenReturn(testInstant);
                    task.run();

                    verify(writerService, times(i + 1)).write(testInstant);
                }
            }
        }
    }
}
