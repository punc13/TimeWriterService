package com.leasinggateway.dto.token;

import lombok.Data;

import java.time.Instant;

@Data
public class TokenStatus {

    private boolean hasToken;
    private boolean valid;
    private Instant expiresAt;
    private long secondsUntilExpiry;
    private long redisTtlSeconds;
}
