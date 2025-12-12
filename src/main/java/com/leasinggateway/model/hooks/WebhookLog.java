package com.leasinggateway.model.hooks;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.leasinggateway.enums.WebhookRecordType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.io.IOException;
import java.time.LocalDateTime;

@Entity
@Table(name = "webhook_log", schema = "leasing_gateway")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class WebhookLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "webhook_data", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String webhookData;

    /**
     * Тип записи: настройка вебхука или уведомление
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "record_type", nullable = false, length = 50)
    @Builder.Default
    private WebhookRecordType recordType = WebhookRecordType.NOTIFICATION;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Методы для удобной работы с JSON
    public JsonNode getWebhookDataAsJson() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readTree(webhookData);
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse webhook data", e);
        }
    }

    public void setWebhookDataFromJson(JsonNode jsonNode) {
        this.webhookData = jsonNode.toString();
    }

    public void setWebhookDataFromObject(Object object) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            this.webhookData = mapper.writeValueAsString(object);
        } catch (IOException e) {
            throw new RuntimeException("Failed to serialize webhook data", e);
        }
    }
}
