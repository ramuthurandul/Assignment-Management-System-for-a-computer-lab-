package com.ams.model;

/** Matches the `admins` table, joined with its parent `users` row. */
public class Admin {
    private int adminId;
    private int userId;
    private String fullName;
    private String username;
    private String email;

    public Admin() { }

    public int getAdminId() { return adminId; }
    public void setAdminId(int adminId) { this.adminId = adminId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() { return fullName; }
}
