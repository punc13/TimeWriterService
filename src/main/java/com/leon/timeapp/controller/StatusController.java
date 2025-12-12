package com.leon.timeapp.controller;

import com.leon.timeapp.buffer.service.BufferService;
import com.leon.timeapp.service.DbWriterService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/status")
public class StatusController {

    private final BufferService bufferService;
    private final DbWriterService dbWriterService;

    public StatusController(
            BufferService bufferService,
            DbWriterService dbWriterService
    ) {
        this.bufferService = bufferService;
        this.dbWriterService = dbWriterService;
    }

    @GetMapping("/status")
    public String status() {
        return String.format(
                "Pending writes: %d, Buffer size: %d",
                dbWriterService.getPendingWrites(),
                bufferService.count()
        );
    }
}
