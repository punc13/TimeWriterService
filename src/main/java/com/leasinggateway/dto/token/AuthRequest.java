package com.leasinggateway.dto.token;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthRequest {
    @JsonProperty("UserName")
    private String userName;
    private String password;
}
