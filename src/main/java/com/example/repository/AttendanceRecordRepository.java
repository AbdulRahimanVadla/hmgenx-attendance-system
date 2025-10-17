package com.example.repository;

import com.example.entity.AttendanceRecord;
import com.example.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {
    
    // Find all records for a specific user
    List<AttendanceRecord> findByUser(User user);
    
    // Find records for a user within a date range
    List<AttendanceRecord> findByUserAndCheckInTimeBetween(User user, LocalDateTime start, LocalDateTime end);
    
    // Find active check-ins (without check-out)
    @Query("SELECT a FROM AttendanceRecord a WHERE a.user = :user AND a.checkOutTime IS NULL")
    Optional<AttendanceRecord> findActiveCheckIn(@Param("user") User user);
    
    // Count active users (users currently checked in)
    @Query("SELECT COUNT(DISTINCT a.user) FROM AttendanceRecord a WHERE a.checkOutTime IS NULL")
    Long countActiveUsers();
    
    // Get today's records
    @Query("SELECT a FROM AttendanceRecord a WHERE DATE(a.checkInTime) = CURRENT_DATE")
    List<AttendanceRecord> findTodayRecords();
    
    // Find records between two dates (for all users) - ADD THIS METHOD
    List<AttendanceRecord> findByCheckInTimeBetween(LocalDateTime start, LocalDateTime end);
    
    // Find records for a specific date
    @Query("SELECT a FROM AttendanceRecord a WHERE DATE(a.checkInTime) = :date")
    List<AttendanceRecord> findByDate(@Param("date") LocalDate date);
    
    // Find records for a specific month
    @Query("SELECT a FROM AttendanceRecord a WHERE YEAR(a.checkInTime) = :year AND MONTH(a.checkInTime) = :month")
    List<AttendanceRecord> findByMonth(@Param("year") int year, @Param("month") int month);
    
    // Check if user has already checked in today
    @Query("SELECT a FROM AttendanceRecord a WHERE a.user = :user AND DATE(a.checkInTime) = CURRENT_DATE AND a.checkOutTime IS NULL")
    Optional<AttendanceRecord> findTodayActiveCheckIn(@Param("user") User user);
    
    // Get user's monthly attendance
    @Query("SELECT a FROM AttendanceRecord a WHERE a.user = :user AND YEAR(a.checkInTime) = :year AND MONTH(a.checkInTime) = :month")
    List<AttendanceRecord> findByUserAndMonth(@Param("user") User user, 
                                             @Param("year") int year, 
                                             @Param("month") int month);
}