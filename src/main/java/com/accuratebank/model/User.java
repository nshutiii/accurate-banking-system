package com.accuratebank.model;

import com.accuratebank.model.enums.Role;
import java.time.LocalDateTime;

/** Model class representing a system user */
public class User {
  private Integer userId;
  private String username;
  private String passwordHash;
  private Role role;
  private String fullName;
  private String email;
  private String branchCode;
  private LocalDateTime createdAt;
  private LocalDateTime lastLogin;
  private boolean isActive;

  // Constructors
  public User() {}

  public User(
      String username,
      String passwordHash,
      Role role,
      String fullName,
      String email,
      String branchCode) {
    this.username = username;
    this.passwordHash = passwordHash;
    this.role = role;
    this.fullName = fullName;
    this.email = email;
    this.branchCode = branchCode;
    this.isActive = true;
  }

  // Getters and Setters
  public Integer getUserId() {
    return userId;
  }

  public void setUserId(Integer userId) {
    this.userId = userId;
  }

  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public void setPasswordHash(String passwordHash) {
    this.passwordHash = passwordHash;
  }

  public Role getRole() {
    return role;
  }

  public void setRole(Role role) {
    this.role = role;
  }

  public String getFullName() {
    return fullName;
  }

  public void setFullName(String fullName) {
    this.fullName = fullName;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getBranchCode() {
    return branchCode;
  }

  public void setBranchCode(String branchCode) {
    this.branchCode = branchCode;
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(LocalDateTime createdAt) {
    this.createdAt = createdAt;
  }

  public LocalDateTime getLastLogin() {
    return lastLogin;
  }

  public void setLastLogin(LocalDateTime lastLogin) {
    this.lastLogin = lastLogin;
  }

  public boolean isActive() {
    return isActive;
  }

  public void setActive(boolean active) {
    isActive = active;
  }

  @Override
  public String toString() {
    return "User{"
        + "userId="
        + userId
        + ", username='"
        + username
        + '\''
        + ", role="
        + role
        + ", fullName='"
        + fullName
        + '\''
        + ", email='"
        + email
        + '\''
        + ", branchCode='"
        + branchCode
        + '\''
        + ", isActive="
        + isActive
        + '}';
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    User user = (User) o;
    return java.util.Objects.equals(userId, user.userId)
        && java.util.Objects.equals(username, user.username);
  }

  @Override
  public int hashCode() {
    return java.util.Objects.hash(userId, username);
  }
}
