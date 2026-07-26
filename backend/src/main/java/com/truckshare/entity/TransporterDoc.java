package com.truckshare.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "transporter_docs")
public class TransporterDoc {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "license_number", nullable = false)
    private String licenseNumber;

    @Column(name = "verification_doc_url", nullable = false)
    private String verificationDocUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationStatus status;

    public TransporterDoc() {}

    public TransporterDoc(Long id, Long userId, String licenseNumber, String verificationDocUrl, VerificationStatus status) {
        this.id = id;
        this.userId = userId;
        this.licenseNumber = licenseNumber;
        this.verificationDocUrl = verificationDocUrl;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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
        private Long id;
        private Long userId;
        private String licenseNumber;
        private String verificationDocUrl;
        private VerificationStatus status;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder userId(Long userId) {
            this.userId = userId;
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

        public TransporterDoc build() {
            return new TransporterDoc(id, userId, licenseNumber, verificationDocUrl, status);
        }
    }
}
