package com.example.sdndemo.service;

import com.example.sdndemo.entity.*;
import com.example.sdndemo.repository.ThreatHuntingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.neo4j.core.Neo4jTemplate;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

@Service
public class ThreatHuntingService {

    @Autowired
    private ThreatHuntingRepository repository;
    
    @Autowired
    private Neo4jTemplate neo4jTemplate;

    public Map<String, Object> detectThreats() {
        Map<String, Object> threats = new HashMap<>();
        
        // 检测已被攻陷的主机
        List<Host> compromisedHosts = repository.findCompromisedHosts();
        threats.put("compromisedHosts", compromisedHosts);

        // 检测暴力破解尝试
        List<Event[]> bruteForceAttempts = repository.findBruteForceAttempts();
        threats.put("bruteForceAttempts", bruteForceAttempts);

        // 检测横向移动路径
        List<List<Host>> lateralMovementPaths = repository.findLateralMovementPaths();
        threats.put("lateralMovementPaths", lateralMovementPaths);

        return threats;
    }

    public String analyzeThreatResults(Map<String, Object> threats) {
        StringBuilder analysis = new StringBuilder();
        analysis.append("威胁检测分析报告:\n\n");

        // 分析已攻陷主机
        List<Host> compromisedHosts = (List<Host>) threats.get("compromisedHosts");
        analysis.append("1. 已攻陷主机检测:\n");
        if (compromisedHosts.isEmpty()) {
            analysis.append("   - 未发现已攻陷的主机\n");
        } else {
            analysis.append("   - 发现 ").append(compromisedHosts.size()).append(" 台已攻陷主机:\n");
            for (Host host : compromisedHosts) {
                analysis.append("     * ").append(host.getName()).append("\n");
            }
        }

        // 分析暴力破解尝试
        List<Event[]> bruteForceAttempts = (List<Event[]>) threats.get("bruteForceAttempts");
        analysis.append("\n2. 暴力破解检测:\n");
        if (bruteForceAttempts.isEmpty()) {
            analysis.append("   - 未发现暴力破解尝试\n");
        } else {
            analysis.append("   - 发现 ").append(bruteForceAttempts.size()).append(" 次可疑的暴力破解尝试:\n");
            for (Event[] events : bruteForceAttempts) {
                analysis.append("     * 源IP: ").append(events[0].getSourceIp())
                       .append(", 时间: ").append(events[0].getTimestamp())
                       .append(" -> ").append(events[1].getTimestamp()).append("\n");
            }
        }

        // 分析横向移动
        List<List<Host>> lateralMovementPaths = (List<List<Host>>) threats.get("lateralMovementPaths");
        analysis.append("\n3. 横向移动检测:\n");
        if (lateralMovementPaths.isEmpty()) {
            analysis.append("   - 未发现横向移动路径\n");
        } else {
            analysis.append("   - 发现 ").append(lateralMovementPaths.size()).append(" 条可疑的横向移动路径:\n");
            for (List<Host> path : lateralMovementPaths) {
                analysis.append("     * 路径: ");
                for (int i = 0; i < path.size(); i++) {
                    analysis.append(path.get(i).getName());
                    if (i < path.size() - 1) {
                        analysis.append(" -> ");
                    }
                }
                analysis.append("\n");
            }
        }

        return analysis.toString();
    }
    
    public List<Map<String, Object>> getAllRelationships() {
        List<Map<String, Object>> relationships = new ArrayList<>();
        
        // 获取用户-IP关系
        String userIpQuery = "MATCH (u:User)-[r:LOGGED_IN_FROM]->(i:IP) RETURN id(u) as sourceId, id(i) as targetId, type(r) as type";
        List<Map<String, Object>> userIpRels = neo4jTemplate.findAll(userIpQuery, Map.class);
        for (Map<String, Object> rel : userIpRels) {
            Map<String, Object> edge = new HashMap<>();
            edge.put("id", "rel_" + relationships.size());
            edge.put("source", "user_" + rel.get("sourceId"));
            edge.put("target", "ip_" + rel.get("targetId"));
            edge.put("label", "LOGGED_IN_FROM");
            relationships.add(edge);
        }
        
        // 获取IP-主机关系
        String ipHostQuery = "MATCH (i:IP)-[r:LOGGED_INTO]->(h:Host) RETURN id(i) as sourceId, id(h) as targetId, type(r) as type, r.technique as technique, r.timestamp as timestamp";
        List<Map<String, Object>> ipHostRels = neo4jTemplate.findAll(ipHostQuery, Map.class);
        for (Map<String, Object> rel : ipHostRels) {
            Map<String, Object> edge = new HashMap<>();
            edge.put("id", "rel_" + relationships.size());
            edge.put("source", "ip_" + rel.get("sourceId"));
            edge.put("target", "host_" + rel.get("targetId"));
            edge.put("label", "LOGGED_INTO");
            edge.put("properties", Map.of(
                "technique", rel.get("technique"),
                "timestamp", rel.get("timestamp")
            ));
            relationships.add(edge);
        }
        
        // 获取主机-主机关系
        String hostHostQuery = "MATCH (h1:Host)-[r:LOGGED_INTO]->(h2:Host) RETURN id(h1) as sourceId, id(h2) as targetId, type(r) as type, r.technique as technique, r.timestamp as timestamp";
        List<Map<String, Object>> hostHostRels = neo4jTemplate.findAll(hostHostQuery, Map.class);
        for (Map<String, Object> rel : hostHostRels) {
            Map<String, Object> edge = new HashMap<>();
            edge.put("id", "rel_" + relationships.size());
            edge.put("source", "host_" + rel.get("sourceId"));
            edge.put("target", "host_" + rel.get("targetId"));
            edge.put("label", "LOGGED_INTO");
            edge.put("properties", Map.of(
                "technique", rel.get("technique"),
                "timestamp", rel.get("timestamp")
            ));
            relationships.add(edge);
        }
        
        // 获取事件序列关系
        String eventSeqQuery = "MATCH (e1:Event)-[r:OCCURRED_BEFORE]->(e2:Event) RETURN id(e1) as sourceId, id(e2) as targetId, type(r) as type";
        List<Map<String, Object>> eventSeqRels = neo4jTemplate.findAll(eventSeqQuery, Map.class);
        for (Map<String, Object> rel : eventSeqRels) {
            Map<String, Object> edge = new HashMap<>();
            edge.put("id", "rel_" + relationships.size());
            edge.put("source", "event_" + rel.get("sourceId"));
            edge.put("target", "event_" + rel.get("targetId"));
            edge.put("label", "OCCURRED_BEFORE");
            relationships.add(edge);
        }
        
        return relationships;
    }
    
    public List<Map<String, Object>> getEntityRelationships(String type, Long id) {
        List<Map<String, Object>> relationships = new ArrayList<>();
        String entityId = type + "_" + id;
        String prefix = type.toLowerCase();
        
        // 构建查询
        String query = "";
        if ("user".equals(prefix)) {
            query = "MATCH (u:User)-[r]->(n) WHERE id(u) = $id RETURN id(u) as sourceId, id(n) as targetId, type(r) as type, labels(n) as targetLabels";
        } else if ("ip".equals(prefix)) {
            query = "MATCH (i:IP)-[r]->(n) WHERE id(i) = $id RETURN id(i) as sourceId, id(n) as targetId, type(r) as type, labels(n) as targetLabels " +
                    "UNION MATCH (n)-[r]->(i:IP) WHERE id(i) = $id RETURN id(n) as sourceId, id(i) as targetId, type(r) as type, labels(n) as sourceLabels";
        } else if ("host".equals(prefix)) {
            query = "MATCH (h:Host)-[r]->(n) WHERE id(h) = $id RETURN id(h) as sourceId, id(n) as targetId, type(r) as type, labels(n) as targetLabels " +
                    "UNION MATCH (n)-[r]->(h:Host) WHERE id(h) = $id RETURN id(n) as sourceId, id(h) as targetId, type(r) as type, labels(n) as sourceLabels";
        } else if ("event".equals(prefix)) {
            query = "MATCH (e:Event)-[r]->(n) WHERE id(e) = $id RETURN id(e) as sourceId, id(n) as targetId, type(r) as type, labels(n) as targetLabels " +
                    "UNION MATCH (n)-[r]->(e:Event) WHERE id(e) = $id RETURN id(n) as sourceId, id(e) as targetId, type(r) as type, labels(n) as sourceLabels";
        }
        
        // 执行查询
        Map<String, Object> params = new HashMap<>();
        params.put("id", id);
        List<Map<String, Object>> results = neo4jTemplate.findAll(query, params, Map.class);
        
        // 处理结果
        for (Map<String, Object> rel : results) {
            Map<String, Object> edge = new HashMap<>();
            edge.put("id", "rel_" + relationships.size());
            
            Long sourceId = (Long) rel.get("sourceId");
            Long targetId = (Long) rel.get("targetId");
            String relType = (String) rel.get("type");
            
            // 确定源节点和目标节点的类型
            String sourceType = "";
            String targetType = "";
            
            if (rel.containsKey("sourceLabels")) {
                List<String> labels = (List<String>) rel.get("sourceLabels");
                sourceType = labels.get(0).toLowerCase();
            } else if (sourceId.equals(id)) {
                sourceType = prefix;
            }
            
            if (rel.containsKey("targetLabels")) {
                List<String> labels = (List<String>) rel.get("targetLabels");
                targetType = labels.get(0).toLowerCase();
            } else if (targetId.equals(id)) {
                targetType = prefix;
            }
            
            edge.put("source", sourceType + "_" + sourceId);
            edge.put("target", targetType + "_" + targetId);
            edge.put("label", relType);
            
            relationships.add(edge);
        }
        
        return relationships;
    }
}