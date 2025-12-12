package com.leasinggateway.dto.hooks;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WebhookItem {

    @JsonProperty("id")
    private String id;

    @JsonProperty("hook_type")
    private String hookType;

    @JsonProperty("url")
    private String url;

    @JsonProperty("status")
    private String status; // "enable" или "error"

    @JsonProperty("errors")
    private List<String> errors;

}
