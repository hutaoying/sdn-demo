package com.example.sdndemo.repository;

import com.example.sdndemo.entity.IP;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IPRepository extends Neo4jRepository<IP, Long> {
}