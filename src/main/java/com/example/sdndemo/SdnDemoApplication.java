package com.example.sdndemo;

import com.example.sdndemo.service.DataInitializationService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SdnDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SdnDemoApplication.class, args);
    }
    
    @Bean
    CommandLineRunner init(DataInitializationService dataInitializationService) {
        return args -> {
            // 初始化示例数据
            dataInitializationService.initializeData();
            System.out.println("示例数据已初始化完成");
        };
    }
}
