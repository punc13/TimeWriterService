package com.leasinggateway.dto.hooks;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WebhookResponse {

    @JsonProperty("id")
    private String id;

    @JsonProperty("hook_type")
    private String hookType;

    @JsonProperty("url")
    private String url;

    @JsonProperty("status")
    private String status;  // "enable" или "error"

    @JsonProperty("secret")
    private String secret;

    // Дополнительно для обработки ошибок:
    @JsonProperty("result")
    private Integer result;

    @JsonProperty("result_description")
    private String result_description;
}
