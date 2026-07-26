package com.truckshare.dto;

import com.truckshare.entity.Role;

public class RegisterRequest {
    private String email;
    private String password;
    private Role role;
    private String licenseNumber;
    private String verificationDocUrl;

    public RegisterRequest() {}

    public RegisterRequest(String email, String password, Role role, String licenseNumber, String verificationDocUrl) {
        this.email = email;
        this.password = password;
        this.role = role;
        this.licenseNumber = licenseNumber;
        this.verificationDocUrl = verificationDocUrl;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getVerificationDocUrl() {
        return verificationDocUrl;
    }

    public void setVerificationDocUrl(String verificationDocUrl) {
        this.verificationDocUrl = verificationDocUrl;
    }
}
