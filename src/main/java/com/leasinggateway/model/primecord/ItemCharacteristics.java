package com.leasinggateway.model.primecord;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "item_characteristics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemCharacteristics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "length")
    private BigDecimal length; // Длина кузова в метрах

    @Column(name = "engine_power")
    private BigDecimal enginePower; // Мощность двигателя в кВт
}
