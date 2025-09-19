package com.example.sdndemo.relationship;

import org.springframework.data.neo4j.core.schema.RelationshipProperties;
import org.springframework.data.neo4j.core.schema.TargetNode;
import org.springframework.data.neo4j.core.schema.RelationshipId;
import com.example.sdndemo.entity.IP;

@RelationshipProperties
public class LoggedInFrom {
    @RelationshipId
    private Long id;

    @TargetNode
    private IP ip;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public IP getIp() {
        return ip;
    }

    public void setIp(IP ip) {
        this.ip = ip;
    }
}