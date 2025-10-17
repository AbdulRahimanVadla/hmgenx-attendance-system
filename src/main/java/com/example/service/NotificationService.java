package com.example.service;

import com.example.repository.AttendanceRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class NotificationService {
    
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    
    @Autowired
    private AttendanceRecordRepository attendanceRepository;
    
    public void broadcastDashboardUpdate() {
        try {
            Map<String, Object> update = new HashMap<>();
            update.put("type", "UPDATE");
            Long activeUsers = attendanceRepository.countActiveUsers();
            update.put("activeUsers", activeUsers != null ? activeUsers : 0);
            update.put("timestamp", System.currentTimeMillis());
            
            messagingTemplate.convertAndSend("/topic/attendance", update);
        } catch (Exception e) {
            System.err.println("Error broadcasting dashboard update: " + e.getMessage());
        }
    }
}