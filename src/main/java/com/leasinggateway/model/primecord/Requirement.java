package com.leasinggateway.model.primecord;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "requirements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class Requirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonProperty("prepayment_percent")
    @Column(name = "prepayment_percent", nullable = false)
    private BigDecimal prepaymentPercent; // Аванс в процентах

    @JsonProperty("leasing_period")
    @Column(name = "leasing_period", nullable = false)
    private Integer leasingPeriod; // Срок лизинга в месяцах

    @JsonProperty("payment_schedule")
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "payment_schedule_id")
    private PaymentSchedule paymentSchedule;

    @JsonProperty("area_operation")
    @Column(name = "area_operation", nullable = false)
    private String areaOperation; // Код региона эксплуатации
}
