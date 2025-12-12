package com.leasinggateway.repository.hooks;

import com.leasinggateway.model.hooks.WebhookLog;
import io.lettuce.core.dynamic.annotation.Param;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface WebhookLogRepository extends JpaRepository<WebhookLog, Long> {

    @Query(value = "SELECT * FROM leasing_gateway.webhook_log " +
            "WHERE record_type = :recordType " +
            "AND webhook_data->>'hook_type' = :hookType", nativeQuery = true)
    List<WebhookLog> findByRecordTypeAndHookType(@Param("recordType") String recordType,
                                                 @Param("hookType") String hookType);

    @Modifying
    @Query(value = "DELETE FROM leasing_gateway.webhook_log WHERE id = :id", nativeQuery = true)
    void deleteById(@NonNull @Param("id") Long id);
}
