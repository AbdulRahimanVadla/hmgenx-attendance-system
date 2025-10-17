package com.example.controller;

import com.example.entity.AttendanceRecord;
import com.example.service.AdminService;
import com.example.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private AttendanceService attendanceService;

    // Real-time dashboard data
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        Map<String, Object> dashboard = adminService.getDashboardData();
        return ResponseEntity.ok(dashboard);
    }

    // Active users count to tell how many people are active upto now
    @GetMapping("/active-users")
    public ResponseEntity<Long> getActiveUsers() {
        Long activeUsers = attendanceService.getActiveUsersCount();
        return ResponseEntity.ok(activeUsers);
    }

    // Daily report -> telling the check in and checkout details
    @GetMapping("/reports/daily")
    public ResponseEntity<List<AttendanceRecord>> getDailyReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<AttendanceRecord> report = adminService.getDailyReport(date);
        return ResponseEntity.ok(report);
    }

    // Export to CSV-> to convert the data into a csv file
    @GetMapping("/export/csv")
    public ResponseEntity<String> exportToCsv(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        String csvData = adminService.exportToCsv(startDate, endDate);
        return ResponseEntity.ok()
                .header("Content-Type", "text/csv")
                .header("Content-Disposition", "attachment; filename=attendance_report.csv")
                .body(csvData);
    }
}