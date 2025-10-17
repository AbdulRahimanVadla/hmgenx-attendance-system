package com.example.service;

import com.example.entity.AttendanceRecord;
import com.example.repository.AttendanceRecordRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.StringWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
public class AdminService {

    @Autowired
    private AttendanceRecordRepository attendanceRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private CacheService cacheService;

    public Map<String, Object> getDashboardData() {
        if (cacheService.isCacheValid()) {
            return cacheService.getDashboardCache();
        }

        Map<String, Object> dashboard = new HashMap<>();
        
        try {
            CompletableFuture<Long> activeUsersFuture = CompletableFuture.supplyAsync(
                () -> attendanceRepository.countActiveUsers()
            );
            
            CompletableFuture<List<AttendanceRecord>> todayRecordsFuture = CompletableFuture.supplyAsync(
                () -> attendanceRepository.findTodayRecords()
            );

            Long activeUsers = activeUsersFuture.get();
            List<AttendanceRecord> todayRecords = todayRecordsFuture.get();
            
            dashboard.put("activeUsers", activeUsers != null ? activeUsers : 0);
            dashboard.put("todayRecords", todayRecords != null ? todayRecords.size() : 0);
            
            List<Map<String, Object>> simplifiedCheckins = new ArrayList<>();
            if (todayRecords != null) {
                for (AttendanceRecord record : todayRecords) {
                    Map<String, Object> simplifiedRecord = new HashMap<>();
                    simplifiedRecord.put("id", record.getId());
                    simplifiedRecord.put("checkInTime", record.getCheckInTime());
                    simplifiedRecord.put("checkOutTime", record.getCheckOutTime());
                    
                    if (record.getUser() != null) {
                        Map<String, Object> userInfo = new HashMap<>();
                        userInfo.put("id", record.getUser().getId());
                        userInfo.put("username", record.getUser().getUsername());
                        userInfo.put("fullName", record.getUser().getFullName());
                        simplifiedRecord.put("user", userInfo);
                    }
                    
                    simplifiedCheckins.add(simplifiedRecord);
                }
            }
            
            dashboard.put("todayCheckins", simplifiedCheckins);
            dashboard.put("cached", true);

            cacheService.setDashboardCache(dashboard, System.currentTimeMillis());
            
        } catch (Exception e) {
            dashboard.put("activeUsers", 0);
            dashboard.put("todayRecords", 0);
            dashboard.put("todayCheckins", new ArrayList<>());
            dashboard.put("error", "Failed to load dashboard data: " + e.getMessage());
        }
        
        return dashboard;
    }

    @Async
    public CompletableFuture<Long> getActiveUsersCountAsync() {
        return CompletableFuture.completedFuture(attendanceRepository.countActiveUsers());
    }

    public List<AttendanceRecord> getDailyReport(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.plusDays(1).atStartOfDay();
        return attendanceRepository.findByCheckInTimeBetween(start, end);
    }

    public String exportToCsv(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay();
        
        List<AttendanceRecord> records = attendanceRepository.findByCheckInTimeBetween(start, end);
        
        try (StringWriter writer = new StringWriter();
             CSVPrinter csvPrinter = new CSVPrinter(writer, CSVFormat.DEFAULT
                     .withHeader("User ID", "Username", "Full Name", "Check-In Time", "Check-Out Time", "Duration"))) {
            
            for (AttendanceRecord record : records) {
                String duration = "Active";
                if (record.getCheckOutTime() != null) {
                    long minutes = java.time.Duration.between(record.getCheckInTime(), record.getCheckOutTime()).toMinutes();
                    double hours = minutes / 60.0;
                    duration = String.format("%.2f hours", hours);
                }
                
                String username = record.getUser() != null ? record.getUser().getUsername() : "Unknown";
                String fullName = record.getUser() != null ? record.getUser().getFullName() : "Unknown";
                Long userId = record.getUser() != null ? record.getUser().getId() : null;
                
                csvPrinter.printRecord(
                    userId,
                    username,
                    fullName,
                    record.getCheckInTime(),
                    record.getCheckOutTime(),
                    duration
                );
            }
            
            csvPrinter.flush();
            return writer.toString();
            
        } catch (Exception e) {
            throw new RuntimeException("Error generating CSV: " + e.getMessage(), e);
        }
    }

    public void broadcastDashboardUpdate() {
        notificationService.broadcastDashboardUpdate();
    }

    public void clearCache() {
        cacheService.clearCache();
    }
}