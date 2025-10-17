package com.example.service;

import com.example.entity.AttendanceRecord;
import com.example.entity.User;
import com.example.repository.AttendanceRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AttendanceService {

    @Autowired
    private AttendanceRecordRepository attendanceRepository;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private CacheService cacheService;

    public AttendanceRecord checkIn(User user) {
        Optional<AttendanceRecord> todayActiveCheckIn = attendanceRepository.findTodayActiveCheckIn(user);
        if (todayActiveCheckIn.isPresent()) {
            throw new IllegalStateException("You already have an active check-in for today. Please check out first.");
        }
        
        Optional<AttendanceRecord> anyActiveCheckIn = attendanceRepository.findActiveCheckIn(user);
        if (anyActiveCheckIn.isPresent()) {
            AttendanceRecord oldRecord = anyActiveCheckIn.get();
            oldRecord.setCheckOutTime(LocalDateTime.now());
            attendanceRepository.save(oldRecord);
        }
        
        AttendanceRecord record = new AttendanceRecord();
        record.setUser(user);
        record.setCheckInTime(LocalDateTime.now());
        AttendanceRecord savedRecord = attendanceRepository.save(record);
        
        // Clear cache and notify using the new services
        cacheService.clearCache();
        notificationService.broadcastDashboardUpdate();
        
        return savedRecord;
    }

    public AttendanceRecord checkOut(User user) {
        AttendanceRecord record;
        
        Optional<AttendanceRecord> todayActiveCheckIn = attendanceRepository.findTodayActiveCheckIn(user);
        if (todayActiveCheckIn.isPresent()) {
            record = todayActiveCheckIn.get();
        } else {
            Optional<AttendanceRecord> anyActiveCheckIn = attendanceRepository.findActiveCheckIn(user);
            if (anyActiveCheckIn.isPresent()) {
                record = anyActiveCheckIn.get();
            } else {
                throw new IllegalStateException("No active check-in found. Please check in first.");
            }
        }
        
        record.setCheckOutTime(LocalDateTime.now());
        AttendanceRecord savedRecord = attendanceRepository.save(record);
        
        // Clear cache and notify using the new services
        cacheService.clearCache();
        notificationService.broadcastDashboardUpdate();
        
        return savedRecord;
    }

    public List<AttendanceRecord> getAttendanceHistory(User user) {
        return attendanceRepository.findByUser(user);
    }

    public List<AttendanceRecord> getAttendanceByDate(User user, LocalDateTime start, LocalDateTime end) {
        return attendanceRepository.findByUserAndCheckInTimeBetween(user, start, end);
    }
    
    public Optional<AttendanceRecord> getTodayActiveCheckIn(User user) {
        return attendanceRepository.findTodayActiveCheckIn(user);
    }
    
    public Long getActiveUsersCount() {
        return attendanceRepository.countActiveUsers();
    }

    @Transactional(readOnly = true)
    public List<AttendanceRecord> getRecentCheckins(int limit) {
        return attendanceRepository.findByCheckInTimeBetween(
            LocalDateTime.now().minusDays(1), 
            LocalDateTime.now()
        ).stream().limit(limit).toList();
    }
}