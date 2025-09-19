package com.example.sdndemo.service;

import com.example.sdndemo.entity.*;
import com.example.sdndemo.repository.ThreatHuntingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.neo4j.core.Neo4jTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class DataInitializationService {

    @Autowired
    private ThreatHuntingRepository repository;

    @Autowired
    private Neo4jTemplate neo4jTemplate;

    @Transactional
    public void initializeData() {
        try {
            // 清除现有数据
            repository.deleteAllNodes();
            
            // 创建用户
            User userA = createUser("UserA", false);
            userA.setRole("普通用户");
            neo4jTemplate.save(userA);
            
            User userB = createUser("UserB", true);
            userB.setRole("管理员");
            neo4jTemplate.save(userB);
    
            // 创建主机
            Host host1 = createHost("Host1", false);
            host1.setOs("Windows 10");
            host1.setIp("192.168.1.101");
            neo4jTemplate.save(host1);
            
            Host host2 = createHost("Host2", true);
            host2.setOs("Linux");
            host2.setIp("192.168.1.102");
            neo4jTemplate.save(host2);
            
            Host host3 = createHost("Host3", false);
            host3.setOs("Windows Server");
            host3.setIp("192.168.1.103");
            neo4jTemplate.save(host3);
    
            // 创建IP
            IP ip1 = createIP("192.168.1.100");
            IP ip2 = createIP("10.0.0.1");
    
            // 创建事件
            LocalDateTime baseTime = LocalDateTime.now();
            Event eventFail = createEvent("Failed Login", baseTime, "10.0.0.1");
            Event eventSuccess = createEvent("Successful Login", baseTime.plusMinutes(5), "10.0.0.1");
            Event eventAccess = createEvent("Sensitive File Access", baseTime.plusMinutes(10), "10.0.0.1");
    
            // 创建关系 - 使用简化的方式
            String cypher;
            Map<String, Object> params;
            
            // 用户与IP的关系
            cypher = "MATCH (u:User {name: $userName}), (i:IP {address: $ipAddress}) " +
                     "CREATE (u)-[r:LOGGED_IN_FROM]->(i)";
            
            params = new HashMap<>();
            params.put("userName", userA.getName());
            params.put("ipAddress", ip1.getAddress());
            neo4jTemplate.query(cypher, params).run();
            
            params = new HashMap<>();
            params.put("userName", userB.getName());
            params.put("ipAddress", ip2.getAddress());
            neo4jTemplate.query(cypher, params).run();
            
            // IP与主机的关系
            cypher = "MATCH (i:IP {address: $ipAddress}), (h:Host {name: $hostName}) " +
                     "CREATE (i)-[r:LOGGED_INTO {technique: $technique}]->(h)";
            
            params = new HashMap<>();
            params.put("ipAddress", ip1.getAddress());
            params.put("hostName", host1.getName());
            params.put("technique", "NTLM");
            neo4jTemplate.query(cypher, params).run();
            
            params = new HashMap<>();
            params.put("ipAddress", ip2.getAddress());
            params.put("hostName", host2.getName());
            params.put("technique", "NTLM");
            neo4jTemplate.query(cypher, params).run();
            
            // 主机与主机的关系
            cypher = "MATCH (h1:Host {name: $hostName1}), (h2:Host {name: $hostName2}) " +
                     "CREATE (h1)-[r:LOGGED_INTO {technique: $technique}]->(h2)";
            
            params = new HashMap<>();
            params.put("hostName1", host2.getName());
            params.put("hostName2", host3.getName());
            params.put("technique", "NTLM");
            neo4jTemplate.query(cypher, params).run();
            
            // 事件序列关系
            cypher = "MATCH (e1:Event {type: $type1}), (e2:Event {type: $type2}) " +
                     "CREATE (e1)-[r:OCCURRED_BEFORE]->(e2)";
            
            params = new HashMap<>();
            params.put("type1", eventFail.getType());
            params.put("type2", eventSuccess.getType());
            neo4jTemplate.query(cypher, params).run();
            
            params = new HashMap<>();
            params.put("type1", eventSuccess.getType());
            params.put("type2", eventAccess.getType());
            neo4jTemplate.query(cypher, params).run();
            
            System.out.println("数据初始化完成");
        } catch (Exception e) {
            System.err.println("数据初始化失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private User createUser(String name, boolean compromised) {
        User user = new User();
        user.setName(name);
        user.setCompromised(compromised);
        return neo4jTemplate.save(user);
    }

    private Host createHost(String name, boolean compromised) {
        Host host = new Host();
        host.setName(name);
        host.setCompromised(compromised);
        return neo4jTemplate.save(host);
    }

    private IP createIP(String address) {
        IP ip = new IP();
        ip.setAddress(address);
        return neo4jTemplate.save(ip);
    }

    private Event createEvent(String type, LocalDateTime timestamp, String sourceIp) {
        Event event = new Event();
        event.setType(type);
        event.setTimestamp(timestamp);
        event.setSourceIp(sourceIp);
        return neo4jTemplate.save(event);
    }
    
    // 简化的方法，不再使用复杂的关系创建
}