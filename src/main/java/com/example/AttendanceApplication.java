package com.example;

import com.example.entity.User;
import com.example.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableAsync
public class AttendanceApplication implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    public static void main(String[] args) {
        SpringApplication.run(AttendanceApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        // Create default admin user if not exists
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User("admin", "admin123", "System Administrator", "ADMIN");
            userRepository.save(admin);
            System.out.println("✅ Default admin user created: admin/admin123");
        }
        
        // Creating a test user
        if (userRepository.findByUsername("testuser").isEmpty()) {
            User testUser = new User("testuser", "test123", "Test User", "USER");
            userRepository.save(testUser);
            System.out.println("✅ Test user created: testuser/test123");
        }
        
        System.out.println("🚀 Attendance Management System Started!");
        System.out.println("📊 The application will be available at a random port (check logs above)");
    }

    // This bean will print the actual port when the server starts
    @Bean
    public ApplicationListener<WebServerInitializedEvent> serverPortLogger() {
        return event -> {
            int port = event.getWebServer().getPort();
            System.out.println("🎯 Application running on: http://localhost:" + port);
            System.out.println("🔗 Access your application at: http://localhost:" + port);
        };
    }
}