package com.leasinggateway.config;

import com.leasinggateway.exception.PcServiceUnavailableException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.util.retry.Retry;

import java.time.Duration;

@Configuration
public class WebClientPoliciesConfig {

    @Bean
    public Duration pcTimeout() {
        return Duration.ofSeconds(5);
    }

    @Bean
    public Retry pcRetryPolicy() {
        return Retry
                .fixedDelay(3, Duration.ofMillis(300))
                .filter(ex -> ex instanceof PcServiceUnavailableException)
                .onRetryExhaustedThrow((spec, signal) ->
                        new PcServiceUnavailableException("Сервис недоступен после повторных попыток")
                );
    }
}
