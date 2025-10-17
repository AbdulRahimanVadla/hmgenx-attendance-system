	package com.example.controller;
	
	import com.example.entity.User;
	import com.example.service.UserService;
	import org.springframework.beans.factory.annotation.Autowired;
	import org.springframework.http.ResponseEntity;
	import org.springframework.web.bind.annotation.*;
	
	@RestController
	@RequestMapping("/api/users")
	public class UserController {
	
	    private final UserService userService;
	
	    @Autowired
	    public UserController(UserService userService) {
	        this.userService = userService;
	    }
	
	    // Register new user
	    @PostMapping("/register")
	    public ResponseEntity<?> registerUser(@RequestBody User user) {
	        try {
	            User savedUser = userService.registerUser(user);
	            return ResponseEntity.ok(savedUser);
	        } catch (IllegalArgumentException e) {
	            return ResponseEntity.badRequest().body(e.getMessage());
	        }
	    }
	
	    // Login
	    @PostMapping("/login")
	    public ResponseEntity<?> loginUser(@RequestBody User user) {
	        boolean authenticated = userService.authenticate(user.getUsername(), user.getPassword());
	        if (authenticated) {
	            return ResponseEntity.ok("Login successful");
	        } else {
	            return ResponseEntity.status(401).body("Invalid username or password");
	        }
	    }
	}
