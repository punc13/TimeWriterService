package com.leasinggateway.dto.primecord;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class ScheduleDTO {
    private String id;
    private BigDecimal prepaymentPercent;
    private BigDecimal prepaymentAmount;
    private BigDecimal prepaymentDiscountAmount;
    private Integer leasingPeriod;
    private Integer scheduleType; // 1 – равномерный, 2 – убывающий
    private LeasingContractDTO leasingContract;
    private List<PaymentDTO> payments;
    private BigDecimal amountRedemption;
    private CommissionDTO commission;
    private DocumentsRequestDTO documents;
    private List<ExtraServiceDTO> extraServices;
}
