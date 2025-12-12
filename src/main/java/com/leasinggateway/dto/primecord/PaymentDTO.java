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
class PaymentDTO {
    private Integer number;
    private BigDecimal amountIncltax;
}
