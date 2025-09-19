package com.example.sdndemo.config;

import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.ai.vectorstore.neo4j.autoconfigure.Neo4jVectorStoreAutoConfiguration;

@Configuration
@EnableAutoConfiguration(exclude = {Neo4jVectorStoreAutoConfiguration.class})
public class AppConfig {
    // 配置类，用于禁用Spring AI Neo4j向量存储自动配置
}