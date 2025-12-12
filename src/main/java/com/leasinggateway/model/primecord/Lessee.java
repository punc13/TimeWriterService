package com.leasinggateway.model.primecord;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "lessees")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class Lessee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonProperty("inn")
    @Column(nullable = false, length = 12)
    private String inn; // 10 цифр ЮЛ, 12 цифр ИП/ФЗЛ

    @JsonProperty("qty_vehicle_owned")
    @Column(name = "qty_vehicle_owned", nullable = false)
    private Integer qtyVehicleOwned; // Количество ТС в собственности

    @JsonProperty("amount_monthly_revenue")
    @Column(name = "amount_monthly_revenue", precision = 15, scale = 2)
    private BigDecimal amountMonthlyRevenue; // Ежемесячная выручка в рублях

    @JsonProperty("qty_realestate_owned")
    @Column(name = "qty_realestate_owned")
    private Integer qtyRealestateOwned; // Количество недвижимости (только для ФЗЛ)

    @Column(nullable = false)
    @JsonProperty("type")
    private Integer type; // 1 – ФЗЛ, 2 – ЮЛ, 3 – ИП
}
