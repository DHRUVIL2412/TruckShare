package com.truckshare.dto;

import com.truckshare.entity.VerificationStatus;

public class TransporterVerificationDto {
    private Long userId;
    private String email;
    private String licenseNumber;
    private String verificationDocUrl;
    private VerificationStatus status;

    public TransporterVerificationDto() {}

    public TransporterVerificationDto(Long userId, String email, String licenseNumber, String verificationDocUrl, VerificationStatus status) {
        this.userId = userId;
        this.email = email;
        this.licenseNumber = licenseNumber;
        this.verificationDocUrl = verificationDocUrl;
        this.status = status;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public VerificationStatus getStatus() {
        return status;
    }

    public void setStatus(VerificationStatus status) {
        this.status = status;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long userId;
        private String email;
        private String licenseNumber;
        private String verificationDocUrl;
        private VerificationStatus status;

        public Builder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder licenseNumber(String licenseNumber) {
            this.licenseNumber = licenseNumber;
            return this;
        }

        public Builder verificationDocUrl(String verificationDocUrl) {
            this.verificationDocUrl = verificationDocUrl;
            return this;
        }

        public Builder status(VerificationStatus status) {
            this.status = status;
            return this;
        }

        public TransporterVerificationDto build() {
            return new TransporterVerificationDto(userId, email, licenseNumber, verificationDocUrl, status);
        }
    }
}
