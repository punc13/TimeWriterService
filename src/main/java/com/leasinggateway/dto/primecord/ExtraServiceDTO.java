package com.leasinggateway.dto.primecord;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class ExtraServiceDTO {
    private Integer code;
    private BigDecimal amount;
    private Integer paymentType; // 1 – отдельный платеж, 2 – включен в график
}
