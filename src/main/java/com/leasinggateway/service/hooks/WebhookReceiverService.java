package com.leasinggateway.service.hooks;

import com.leasinggateway.model.hooks.WebhookLog;

public interface WebhookReceiverService {
    WebhookLog receivePrimecordWebhook(byte[] rawBody, String signature) throws Exception;
}
