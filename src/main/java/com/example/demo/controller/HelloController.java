package com.example.demo.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
public class HelloController {

    @GetMapping("/status")
    public Map<String,String> getStatus() {
        return Map.of(
                "status","running",
                "version","4.0.2",
                "environment","development"
            );
                
    }

}
