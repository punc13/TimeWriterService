package com.leon.timeapp.buffer.repository;

import com.leon.timeapp.buffer.model.BufferEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BufferRepository extends JpaRepository<BufferEntry, Long> {

    List<BufferEntry> findTop100ByOrderByIdAsc();

    @Query("SELECT MIN(b.sequence) FROM BufferEntry b")
    Long findMinSequence();
}
