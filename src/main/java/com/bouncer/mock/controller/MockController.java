package com.bouncer.mock.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api")
public class MockController {

    @Value("${INSTANCE_ID:UNKNOWN}")
    private String instanceId;

    @GetMapping("/hello")
    public Map<String, Object> hello() {
        return Map.of(
            "instance", instanceId,
            "timestamp", System.currentTimeMillis(),
            "message", "Hello from Bouncer Mock Service"
        );
    }

    @GetMapping("/slow")
    public Map<String, Object> slow() throws InterruptedException {
        long delay = ThreadLocalRandom.current().nextLong(100, 801);
        Thread.sleep(delay);
        return Map.of(
            "instance", instanceId,
            "timestamp", System.currentTimeMillis(),
            "delayMs", delay
        );
    }

    @GetMapping("/fail")
    public ResponseEntity<Map<String, Object>> fail() {
        return ResponseEntity.internalServerError().body(Map.of(
            "instance", instanceId,
            "timestamp", System.currentTimeMillis(),
            "error", "Simulated failure"
        ));
    }
}
