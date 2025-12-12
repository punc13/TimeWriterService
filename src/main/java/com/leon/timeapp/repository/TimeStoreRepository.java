package com.leon.timeapp.repository;

import com.leon.timeapp.model.TimeStoreEntity;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface TimeStoreRepository extends JpaRepository<TimeStoreEntity, Long> {

    /**
     * Добавляем время в массив times строго в конец,
     * сохраняя порядок вставки без сортировки.
     */
    @Modifying
    @Query(value = """
        UPDATE time_service.time_store
        SET times = array_append(times, CAST(:t AS timestamptz))
        WHERE id = 1
   """,
            nativeQuery = true
    )
    @Transactional
    void append(@Param("t") Instant timestamp);

    @Query(value = "SELECT 1", nativeQuery = true)
    void checkConnection();
}
