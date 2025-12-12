package com.leasinggateway.service.test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class Main {
    public static void main(String[] args) throws Exception {
        String secret = "F695F7E03765570A95413B40CD37B7E555B0EF40C242422C57117DE3194D7685"; // тот же, что в базе
        String body = """
                 {
                   "request_id": "83ff7f1f-95b3-48d1-806c-ea46d50e4eee",
                   "hook_type": "new_request",
                   "event_time": "2024-07-17T12:47:46.253001Z"
                 }
        """;

        Mac sha256_HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec key = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        sha256_HMAC.init(key);

        byte[] hash = sha256_HMAC.doFinal(body.getBytes(StandardCharsets.UTF_8));
        String signature = Base64.getEncoder().encodeToString(hash);

        System.out.println("X-Signature: " + signature);
    }
}
