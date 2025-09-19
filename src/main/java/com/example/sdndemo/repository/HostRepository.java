package com.example.sdndemo.repository;

import com.example.sdndemo.entity.Host;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HostRepository extends Neo4jRepository<Host, Long> {
}