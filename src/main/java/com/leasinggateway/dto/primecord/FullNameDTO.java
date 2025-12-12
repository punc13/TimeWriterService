package com.leasinggateway.dto.primecord;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
class FullNameDTO {
    private String firstname;
    private String lastname;
    private String middlename;
}
