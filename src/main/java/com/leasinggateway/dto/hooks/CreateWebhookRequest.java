package com.leasinggateway.dto.hooks;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CreateWebhookRequest {

    @JsonProperty("url")
    @NotBlank(message = "URL обязателен")
    @Pattern(regexp = "^https?://.*", message = "URL должен начинаться с http:// или https://")
    private String url;

    @JsonProperty("hook_type")
    @NotBlank(message = "Тип вебхука обязателен")
    @Pattern(regexp = "new_request|schedule_status_change",
            message = "Тип вебхука должен быть: new_request или schedule_status_change")
    private String hookType;
}
