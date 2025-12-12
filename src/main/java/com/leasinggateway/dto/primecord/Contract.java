package com.leasinggateway.dto.primecord;

import java.time.LocalDateTime;
import java.util.List;

public record Contract(
        String currency,
        String balanceholder,
        String advancepayment,
        LocalDateTime leasingdate,
        Double cost,
        Integer number,
        String leasingproduct,
        Double advancepercent,
        Double advance,
        Boolean issubsidy,
        Integer leasingterm,
        String paymentschedule,
        Double redemptionpercent,
        Double redemption,
        Double comissionpercent,
        Double comission,
        String agent,
        Double agencyfee,
        Boolean included,
        List<AdvancePayment> advancepayments,
        List<SupplierPayment> supplierpayments,
        LocalDateTime deliverydate,
        String currencyDKP,
        String autoindustry
) {}

record AdvancePayment(
        LocalDateTime date
) {}

record SupplierPayment(
        LocalDateTime date,
        Double paymentpercent
) {}
