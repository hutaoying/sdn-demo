package com.example.sdndemo.relationship;

import org.springframework.data.neo4j.core.schema.RelationshipProperties;
import org.springframework.data.neo4j.core.schema.TargetNode;
import org.springframework.data.neo4j.core.schema.RelationshipId;
import com.example.sdndemo.entity.Event;

@RelationshipProperties
public class OccurredBefore {
    @RelationshipId
    private Long id;

    @TargetNode
    private Event nextEvent;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Event getNextEvent() {
        return nextEvent;
    }

    public void setNextEvent(Event nextEvent) {
        this.nextEvent = nextEvent;
    }
}