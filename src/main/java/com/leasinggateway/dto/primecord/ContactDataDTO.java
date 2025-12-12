package com.leasinggateway.dto.primecord;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class ContactDataDTO {
    private BuyerContactDTO buyerContact;
    private SupplierManagerDTO supplierManager;
    private PlatformManagerDTO platformManager;
}
