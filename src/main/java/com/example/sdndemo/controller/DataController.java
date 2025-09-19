package com.example.sdndemo.controller;

import com.example.sdndemo.service.DataInitializationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/data")
public class DataController {

    @Autowired
    private DataInitializationService dataInitializationService;

    @PostMapping("/initialize")
    public ResponseEntity<String> initializeData() {
        try {
            dataInitializationService.initializeData();
            return ResponseEntity.ok("数据初始化成功");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("数据初始化失败: " + e.getMessage());
        }
    }
}