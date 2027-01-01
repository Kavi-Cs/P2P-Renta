package com.example.p2prentalapp.data.model;
public class User {
    private String uid;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String role; // "Renter" or "Owner"
    private boolean isVerified;
    // Required empty constructor for Firestore serialization
    public User() {
    }
    public User(String uid, String fullName, String email, String phoneNumber, String role, boolean isVerified) {
        this.uid = uid;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.role = role;
        this.isVerified = isVerified;
    }
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public boolean isVerified() { return isVerified; }
    public void setVerified(boolean verified) { isVerified = verified; }
}
