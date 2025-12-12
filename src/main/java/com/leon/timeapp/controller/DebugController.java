package com.leon.timeapp.controller;

import com.leon.timeapp.buffer.repository.BufferRepository;
import com.leon.timeapp.buffer.service.BufferService;
import com.leon.timeapp.repository.TimeStoreRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@Slf4j
@RestController
@RequestMapping("/debug")
@Tag(name = "Debug API", description = "API для отладки и тестирования")
public class DebugController {

    @Autowired
    private TimeStoreRepository repository;

    @Autowired
    private BufferService bufferService;

    @GetMapping("/test-append")
    public String testAppend() {
        try {
            repository.append(Instant.now());
            return "Success at " + Instant.now();
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    @GetMapping("/check-data")
    public String checkData() {
        return repository.findById(1L)
                .map(entity -> "ID: " + entity.getId() +
                        ", Times count: " + (entity.getTimes() != null ? entity.getTimes().size() : 0) +
                        ", Times: " + entity.getTimes())
                .orElse("No data found for ID 1");
    }

    @PostMapping("/addToBuffer")
    public String addToBuffer(Instant timestamp) {
        bufferService.add(timestamp);
        return "Время сохранилось в H2";
    }
}
