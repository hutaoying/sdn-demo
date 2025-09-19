package com.example.sdndemo.controller;

import com.example.sdndemo.entity.*;
import com.example.sdndemo.repository.*;
import com.example.sdndemo.service.ThreatHuntingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/visualization")
public class VisualizationController {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private IPRepository ipRepository;
    
    @Autowired
    private HostRepository hostRepository;
    
    @Autowired
    private EventRepository eventRepository;
    
    @Autowired
    private ThreatHuntingService threatHuntingService;

    @GetMapping("/graph-data")
    public Map<String, Object> getGraphData() {
        Map<String, Object> result = new HashMap<>();
        
        // 获取所有节点
        List<Map<String, Object>> nodes = new ArrayList<>();
        
        // 添加用户节点
        for (User user : userRepository.findAll()) {
            Map<String, Object> node = new HashMap<>();
            node.put("id", "user_" + user.getId());
            node.put("label", user.getName());
            node.put("type", "user");
            Map<String, Object> props = new HashMap<>();
            props.put("name", user.getName());
            props.put("role", user.getRole() != null ? user.getRole() : "未知");
            props.put("compromised", user.isCompromised());
            node.put("properties", props);
            nodes.add(node);
        }
        
        // 添加IP节点
        for (IP ip : ipRepository.findAll()) {
            Map<String, Object> node = new HashMap<>();
            node.put("id", "ip_" + ip.getId());
            node.put("label", ip.getAddress());
            node.put("type", "ip");
            Map<String, Object> props = new HashMap<>();
            props.put("address", ip.getAddress());
            node.put("properties", props);
            nodes.add(node);
        }
        
        // 添加主机节点
        for (Host host : hostRepository.findAll()) {
            Map<String, Object> node = new HashMap<>();
            node.put("id", "host_" + host.getId());
            node.put("label", host.getName());
            node.put("type", "host");
            Map<String, Object> props = new HashMap<>();
            props.put("name", host.getName());
            props.put("compromised", host.isCompromised());
            if (host.getOs() != null) props.put("os", host.getOs());
            if (host.getIp() != null) props.put("ip", host.getIp());
            node.put("properties", props);
            nodes.add(node);
        }
        
        // 添加事件节点
        for (Event event : eventRepository.findAll()) {
            Map<String, Object> node = new HashMap<>();
            node.put("id", "event_" + event.getId());
            node.put("label", event.getType());
            node.put("type", "event");
            Map<String, Object> props = new HashMap<>();
            props.put("type", event.getType());
            if (event.getTimestamp() != null) props.put("timestamp", event.getTimestamp().toString());
            if (event.getSourceIp() != null) props.put("sourceIp", event.getSourceIp());
            node.put("properties", props);
            nodes.add(node);
        }
        
        // 获取所有关系
        List<Map<String, Object>> edges = threatHuntingService.getAllRelationships();
        
        result.put("nodes", nodes);
        result.put("edges", edges);
        
        return result;
    }
    
    @GetMapping("/entity/{type}/{id}/relationships")
    public List<Map<String, Object>> getEntityRelationships(
            @PathVariable("type") String type,
            @PathVariable("id") Long id) {
        return threatHuntingService.getEntityRelationships(type, id);
    }
}