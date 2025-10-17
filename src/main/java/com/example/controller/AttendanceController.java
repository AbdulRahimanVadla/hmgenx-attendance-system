	package com.example.controller;
	
	import com.example.entity.AttendanceRecord;
	import com.example.entity.User;
	import com.example.service.AttendanceService;
	import com.example.service.UserService;
	import org.springframework.beans.factory.annotation.Autowired;
	import org.springframework.http.ResponseEntity;
	import org.springframework.web.bind.annotation.*;
	
	import java.util.List;
	
	@RestController
	@RequestMapping("/api/attendance")
	public class AttendanceController {
	
	    private final AttendanceService attendanceService;
	    private final UserService userService;
	
	    @Autowired
	    public AttendanceController(AttendanceService attendanceService, UserService userService) {
	        this.attendanceService = attendanceService;
	        this.userService = userService;
	    }
	
	    // Check-in time
	    @PostMapping("/checkin/{username}")
	    public ResponseEntity<?> checkIn(@PathVariable String username) {
	        if (userService.findByUsername(username).isEmpty()) {
	            return ResponseEntity.badRequest().body("User not found");
	        }
	        User user = userService.findByUsername(username).get();
	        AttendanceRecord record = attendanceService.checkIn(user);
	        return ResponseEntity.ok(record);
	    }
	
	    // Check-out time
	    @PostMapping("/checkout/{username}")
	    public ResponseEntity<?> checkOut(@PathVariable String username) {
	        if (userService.findByUsername(username).isEmpty()) {
	            return ResponseEntity.badRequest().body("User not found");
	        }
	        User user = userService.findByUsername(username).get();
	        AttendanceRecord record = attendanceService.checkOut(user);
	        if (record == null) {
	            return ResponseEntity.badRequest().body("No active check-in found for user");
	        }
	        return ResponseEntity.ok(record);
	    }
	
	    // Attendance history -> tells the history of the attendance
	    @GetMapping("/history/{username}")
	    public ResponseEntity<?> getHistory(@PathVariable String username) {
	        if (userService.findByUsername(username).isEmpty()) {
	            return ResponseEntity.badRequest().body("User not found");
	        }
	        User user = userService.findByUsername(username).get();
	        List<AttendanceRecord> history = attendanceService.getAttendanceHistory(user);
	        return ResponseEntity.ok(history);
	    }
	}
