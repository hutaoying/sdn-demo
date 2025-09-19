package com.example.sdndemo;

import com.example.sdndemo.entity.*;
import com.example.sdndemo.service.DataInitializationService;
import com.example.sdndemo.service.ThreatHuntingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.Map;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class ThreatHuntingTests {

    @Autowired
    private DataInitializationService dataInitializationService;

    @Autowired
    private ThreatHuntingService threatHuntingService;

    @BeforeEach
    void setUp() {
        dataInitializationService.initializeData();
    }

    @Test
    void testCompromisedHostsDetection() {
        Map<String, Object> threats = threatHuntingService.detectThreats();
        List<Host> compromisedHosts = (List<Host>) threats.get("compromisedHosts");
        
        assertNotNull(compromisedHosts);
        assertFalse(compromisedHosts.isEmpty());
        assertEquals(1, compromisedHosts.size());
        assertEquals("Host2", compromisedHosts.get(0).getName());
    }

    @Test
    void testBruteForceDetection() {
        Map<String, Object> threats = threatHuntingService.detectThreats();
        List<Event[]> bruteForceAttempts = (List<Event[]>) threats.get("bruteForceAttempts");
        
        assertNotNull(bruteForceAttempts);
        assertFalse(bruteForceAttempts.isEmpty());
        
        Event[] attempt = bruteForceAttempts.get(0);
        assertEquals("Failed Login", attempt[0].getType());
        assertEquals("Successful Login", attempt[1].getType());
        assertEquals("10.0.0.1", attempt[0].getSourceIp());
    }

    @Test
    void testLateralMovementDetection() {
        Map<String, Object> threats = threatHuntingService.detectThreats();
        List<List<Host>> lateralMovementPaths = (List<List<Host>>) threats.get("lateralMovementPaths");
        
        assertNotNull(lateralMovementPaths);
        assertFalse(lateralMovementPaths.isEmpty());
        
        List<Host> path = lateralMovementPaths.get(0);
        assertEquals(2, path.size());
        assertEquals("Host2", path.get(0).getName());
        assertEquals("Host3", path.get(1).getName());
    }

    @Test
    void testThreatAnalysis() {
        Map<String, Object> threats = threatHuntingService.detectThreats();
        String analysis = threatHuntingService.analyzeThreatResults(threats);
        
        assertNotNull(analysis);
        assertTrue(analysis.contains("威胁检测分析报告"));
        assertTrue(analysis.contains("已攻陷主机检测"));
        assertTrue(analysis.contains("暴力破解检测"));
        assertTrue(analysis.contains("横向移动检测"));
        assertTrue(analysis.contains("Host2"));
    }
}