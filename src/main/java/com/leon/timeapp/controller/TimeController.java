package com.leon.timeapp.controller;

import com.leon.timeapp.model.TimeStoreEntity;
import com.leon.timeapp.repository.TimeStoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@RestController
@RequestMapping("/api/time")
public class TimeController {

    @Autowired
    private final TimeStoreRepository repository;

    public TimeController(TimeStoreRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/getTimes")
    public List<TimeStoreEntity> getTimes() {
        return repository.findAll();
    }
}
