package com.example.controller;

import com.example.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

import java.util.HashMap;
import java.util.Map;

@Controller
public class WebSocketController {

    @Autowired
    private AttendanceService attendanceService;

    @MessageMapping("/checkin")
    @SendTo("/topic/attendance")
    public Map<String, Object> handleCheckIn() {
        Map<String, Object> response = new HashMap<>();
        response.put("type", "CHECKIN");
        response.put("activeUsers", attendanceService.getActiveUsersCount());
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }

    @MessageMapping("/checkout")
    @SendTo("/topic/attendance")
    public Map<String, Object> handleCheckOut() {
        Map<String, Object> response = new HashMap<>();
        response.put("type", "CHECKOUT");
        response.put("activeUsers", attendanceService.getActiveUsersCount());
        response.put("timestamp", System.currentTimeMillis());
        return response;
    }
}