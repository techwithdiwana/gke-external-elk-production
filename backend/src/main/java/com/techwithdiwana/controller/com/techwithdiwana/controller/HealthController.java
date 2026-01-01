package com.techwithdiwana.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")   // ⭐ THIS IS THE KEY FIX
public class HealthController {

    @GetMapping("/")
    public String home() {
        return "Backend is running - TechWithDiwana";
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}
