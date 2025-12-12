package com.leasinggateway.dto.token;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {

    @JsonProperty("access_token")
    String accessToken;

    @JsonProperty("expiry_date")
    String expiryDate;
}
