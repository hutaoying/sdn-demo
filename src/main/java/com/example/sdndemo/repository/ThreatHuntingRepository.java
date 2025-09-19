package com.example.sdndemo.repository;

import com.example.sdndemo.entity.*;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ThreatHuntingRepository extends Neo4jRepository<User, Long> {
    
    @Query("MATCH (n) DETACH DELETE n")
    void deleteAllNodes();

    @Query("""
        MATCH (host:Host)
        WHERE host.compromised = true
        RETURN host
    """)
    List<Host> findCompromisedHosts();

    @Query("""
        MATCH (event1:Event)-[r:OCCURRED_BEFORE*]->(event2:Event)
        WHERE event1.type = 'Failed Login' AND event2.type = 'Successful Login'
        AND event1.source_ip = event2.source_ip
        AND duration.between(event1.timestamp, event2.timestamp).minutes <= 5
        RETURN event1, event2
    """)
    List<Event[]> findBruteForceAttempts();

    @Query("""
        MATCH p = (host1:Host {compromised: true})-[r:LOGGED_INTO*]->(host2:Host {compromised: false})
        RETURN p
    """)
    List<List<Host>> findLateralMovementPaths();
}