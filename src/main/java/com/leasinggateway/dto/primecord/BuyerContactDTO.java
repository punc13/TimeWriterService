package com.leasinggateway.dto.primecord;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class BuyerContactDTO {
    private FullNameDTO fullname;
    private String phoneNumber;
    private String email;
}
