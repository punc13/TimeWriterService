package com.leasinggateway.service.hooks;

import com.leasinggateway.dto.hooks.CreateWebhookRequest;
import com.leasinggateway.dto.hooks.WebhookItem;
import com.leasinggateway.dto.hooks.WebhookResponse;
import reactor.core.publisher.Mono;

import java.util.List;

public interface WebHookService {
    Mono<WebhookResponse> createWebhook(CreateWebhookRequest createWebhookRequest);

    Mono<String> deleteWebhook(String hookType);

    Mono<List<WebhookItem>> getWebhooks();
}
