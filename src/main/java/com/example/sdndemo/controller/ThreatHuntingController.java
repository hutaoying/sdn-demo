package com.example.sdndemo.controller;

import com.example.sdndemo.service.DataInitializationService;
import com.example.sdndemo.service.ThreatHuntingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/threat-hunting")
public class ThreatHuntingController {

    @Autowired
    private DataInitializationService dataInitializationService;

    @Autowired
    private ThreatHuntingService threatHuntingService;

    @PostMapping("/initialize")
    public String initializeData() {
        dataInitializationService.initializeData();
        return "示例数据初始化完成";
    }

    @GetMapping("/detect")
    public String detectThreats() {
        Map<String, Object> threats = threatHuntingService.detectThreats();
        return threatHuntingService.analyzeThreatResults(threats);
    }
}