package com.truckshare.dto;

import com.truckshare.entity.Role;
import com.truckshare.entity.VerificationStatus;

public class AuthResponse {
    private String token;
    private String email;
    private Role role;
    private VerificationStatus verificationStatus;

    public AuthResponse() {}

    public AuthResponse(String token, String email, Role role, VerificationStatus verificationStatus) {
        this.token = token;
        this.email = email;
        this.role = role;
        this.verificationStatus = verificationStatus;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public VerificationStatus getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(VerificationStatus verificationStatus) {
        this.verificationStatus = verificationStatus;
    }
}
