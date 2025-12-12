package com.leon.timeapp.buffer.service.impl;

import com.leon.timeapp.buffer.repository.BufferRepository;
import com.leon.timeapp.repository.TimeStoreRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

import com.leon.timeapp.buffer.model.BufferEntry;
import org.mockito.ArgumentCaptor;

import java.time.Instant;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class BufferServiceImplTest {

    private final BufferRepository repository = mock(BufferRepository.class);
    private final TimeStoreRepository timeStoreRepository = mock(TimeStoreRepository.class);
    private final BufferServiceImpl bufferServiceImpl = new BufferServiceImpl(repository, timeStoreRepository);

    @Test
    public void addTest() {

        Instant testTime = Instant.parse("2024-01-15T10:30:00Z");
        ArgumentCaptor<BufferEntry> captor = ArgumentCaptor.forClass(BufferEntry.class);

        bufferServiceImpl.add(testTime);

        verify(repository).save(captor.capture());
        BufferEntry savedEntry = captor.getValue();
        assertEquals(testTime, savedEntry.getTimestamp());
    }

    @Test
    public void addToFrontTest() {

        Instant testTime = Instant.parse("2024-01-15T10:30:00Z");
        when(repository.findMinSequence()).thenReturn(100L);
        ArgumentCaptor<BufferEntry> captor = ArgumentCaptor.forClass(BufferEntry.class);

        bufferServiceImpl.addToFront(testTime);

        verify(repository).save(captor.capture());
        BufferEntry savedEntry = captor.getValue();
        assertEquals(testTime, savedEntry.getTimestamp());
        assertEquals(99L, savedEntry.getSequence());
    }

    @Test
    public void addToFrontTest_whenMinSequenceIsNull() {

        Instant testTime = Instant.parse("2024-01-15T10:30:00Z");
        when(repository.findMinSequence()).thenReturn(null);
        ArgumentCaptor<BufferEntry> captor = ArgumentCaptor.forClass(BufferEntry.class);

        bufferServiceImpl.addToFront(testTime);

        verify(repository).save(captor.capture());
        BufferEntry savedEntry = captor.getValue();
        assertEquals(testTime, savedEntry.getTimestamp());
        assertEquals(-1L, savedEntry.getSequence());
    }

    @Test
    public void countTest() {
        long expectedCount = 42L;
        when(repository.count()).thenReturn(expectedCount);

        long actualCount = bufferServiceImpl.count();

        assertEquals(expectedCount, actualCount);
        verify(repository).count();
    }

    @Test
    public void flushBufferTest() {

        Instant time1 = Instant.parse("2024-01-15T10:30:00Z");
        Instant time2 = Instant.parse("2024-01-15T10:30:01Z");

        BufferEntry entry1 = new BufferEntry();
        entry1.setId(1L);
        entry1.setTimestamp(time1);

        BufferEntry entry2 = new BufferEntry();
        entry2.setId(2L);
        entry2.setTimestamp(time2);

        when(repository.findTop100ByOrderByIdAsc())
                .thenReturn(Arrays.asList(entry1, entry2))
                .thenReturn(Collections.singletonList(entry2))
                .thenReturn(Collections.emptyList());

        bufferServiceImpl.flushBuffer();

        verify(timeStoreRepository).append(time1);
        verify(timeStoreRepository).append(time2);
        verify(repository).delete(entry1);
        verify(repository).delete(entry2);
    }

    @Test
    public void flushBufferTest_whenEmpty() {

        when(repository.findTop100ByOrderByIdAsc())
                .thenReturn(Collections.emptyList());

        bufferServiceImpl.flushBuffer();

        verify(timeStoreRepository, never()).append(any());
        verify(repository, never()).delete(any());
    }

    @Test
    public void flushBufferTest_whenAppendFails() {

        Instant testTime = Instant.parse("2024-01-15T10:30:00Z");
        BufferEntry entry = new BufferEntry();
        entry.setId(1L);
        entry.setTimestamp(testTime);

        when(repository.findTop100ByOrderByIdAsc())
                .thenReturn(Collections.singletonList(entry))
                .thenReturn(Collections.emptyList());

        RuntimeException expectedException = new RuntimeException("DB error");
        doThrow(expectedException).when(timeStoreRepository).append(testTime);

        when(repository.findMinSequence()).thenReturn(10L);

        RuntimeException thrown = assertThrows(RuntimeException.class,
                bufferServiceImpl::flushBuffer);
        assertEquals(expectedException, thrown);

        ArgumentCaptor<BufferEntry> captor = ArgumentCaptor.forClass(BufferEntry.class);
        verify(repository).save(captor.capture());
        assertEquals(testTime, captor.getValue().getTimestamp());
        assertEquals(9L, captor.getValue().getSequence());
    }

    @Test
    public void flushBufferTest_whenBufferNotEmptyAfterLoop_shouldLogInfo() {

        BufferServiceImpl spyBufferService = spy(bufferServiceImpl);

        Instant time1 = Instant.parse("2024-01-15T10:30:00Z");
        BufferEntry entry1 = new BufferEntry();
        entry1.setId(1L);
        entry1.setTimestamp(time1);

        when(repository.findTop100ByOrderByIdAsc())
                .thenReturn(Collections.singletonList(entry1))
                .thenReturn(Collections.emptyList());

        doReturn(false).when(spyBufferService).isEmpty();

        spyBufferService.flushBuffer();

        verify(timeStoreRepository).append(time1);
        verify(repository).delete(entry1);
    }

    @Test
    public void isEmptyTest() {

        when(repository.count()).thenReturn(0L);

        boolean result = bufferServiceImpl.isEmpty();

        assertTrue(result);
        verify(repository).count();
    }

    @Test
    public void isEmptyTest_whenNotEmpty() {

        when(repository.count()).thenReturn(5L);

        boolean result = bufferServiceImpl.isEmpty();

        assertFalse(result);
    }

    @Test
    public void pollTest() {

        Instant expectedTime = Instant.parse("2024-01-15T10:30:00Z");
        BufferEntry entry = new BufferEntry();
        entry.setId(1L);
        entry.setTimestamp(expectedTime);

        when(repository.findTop100ByOrderByIdAsc())
                .thenReturn(Collections.singletonList(entry));

        Instant result = bufferServiceImpl.poll();

        assertEquals(expectedTime, result);
        verify(repository).delete(entry);
    }

    @Test
    public void pollTest_whenEmpty() {

        when(repository.findTop100ByOrderByIdAsc())
                .thenReturn(Collections.emptyList());

        Instant result = bufferServiceImpl.poll();

        assertNull(result);
        verify(repository, never()).delete(any());
    }
}
