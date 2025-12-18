# Accurate Banking System - Project Presentation

## 1. Introduction
- **Project Name**: Accurate Banking System
- **Objective**: Develop a comprehensive banking application with core financial functionalities.
- **Technology Stack**: Java 11, PostgreSQL, JDBC, Swing (GUI), JUnit 5, Docker.

## 2. Architecture & Design
- **MVC Pattern**: Clear separation of concerns (Model, View, Controller).
- **DAO Pattern**: Data Access Objects for efficient database interaction (`AccountDAO`, `UserDAO`, etc.).
- **Singleton Pattern**: `DatabaseConnection` implemented as a thread-safe Singleton to manage database connections efficiently.
- **Security**: 
    - BCrypt hashing for password security.
    - PreparedStatement for SQL injection prevention.

## 3. Key Features
- **User Management**: Registration, Login, Role-based access (Admin, Teller, Customer).
- **Account Management**: Create, Update, Delete, View accounts.
- **Transactions**: Deposit, Withdrawal, Transfer (with atomic transactions).
- **Reporting**: Transaction history, total balance calculation.

## 4. Coding Standards & Quality
- **Google Java Style**: Enforced formatting for clean, readable code.
- **Version Control**: Structured Git usage with proper `.gitignore`.
- **Testing**: Comprehensive unit tests (JUnit 5) covering Services and DAOs.
    - Mocking database connections for isolation.
    - Verified all tests passing.

## 5. Deployment
- **Dockerization**: Containerized application using a multi-stage `Dockerfile`.
    - Stage 1: Build using `maven-eclipse-temurin-11`.
    - Stage 2: Runtime using `openjdk:11-jre-slim`.
- **Portability**: Easy to deploy across environments.

## 6. Conclusion
- The "Accurate Banking System" meets all functional and non-functional requirements.
- Robust, secure, and maintainable codebase.
