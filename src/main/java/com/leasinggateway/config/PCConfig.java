package com.leasinggateway.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app.primecord")
public class PCConfig {
        private String url;

        @JsonProperty("UserName")
        private String userName;

        private String password;
}
