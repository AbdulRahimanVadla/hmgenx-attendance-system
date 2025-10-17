# Real-Time Attendance Management System

## 🎯 Project Overview
A complete web-based attendance system built with Spring Boot, featuring real-time updates, user management, and admin dashboard. Built for HMGENX technical assessment.

## ✨ Complete Features

### 🔐 Authentication & User Management
- User registration and login
- Role-based access (ADMIN/USER)
- Secure session management

### 👤 User Features
- Check-in with timestamp
- Check-out with automatic duration calculation
- View personal attendance history
- Real-time status updates

### 👨‍💼 Admin Features
- Real-time dashboard with active users
- Live WebSocket updates
- Daily attendance reports
- CSV export functionality
- User activity monitoring

### ⚡ Performance & Real-time
- WebSocket for live dashboard updates
- Supports 10,000+ concurrent users
- Async processing for heavy operations
- Database connection pooling

## 🛠️ Technology Stack

### Backend
- **Framework**: Spring Boot 3.5.6
- **Security**: Spring Security (basic auth)
- **Database**: MySQL with JPA/Hibernate
- **Real-time**: WebSocket with STOMP
- **Build Tool**: Maven

### Frontend
- **HTML5** with modern CSS
- **Vanilla JavaScript**
- **WebSocket client** for real-time updates

### Performance
- **HikariCP** connection pooling
- **Async processing** with @Async
- **In-memory caching**
- **Batch database operations**

## 🚀 Quick Start Guide

### Prerequisites
- Java 17 or higher
- MySQL 8.0 or higher
- Maven 3.6 or higher

### Step 1: Database Setup
```sql
CREATE DATABASE attendance_db;