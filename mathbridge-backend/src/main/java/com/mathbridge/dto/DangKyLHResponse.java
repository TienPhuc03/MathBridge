package com.mathbridge.dto;

/**
 * DTO cho response đăng ký khóa học
 */
public class DangKyLHResponse {
    private String registrationId;
    private String studentId;
    private String email;

    public DangKyLHResponse() {}

    public DangKyLHResponse(String registrationId, String studentId, String email) {
        this.registrationId = registrationId;
        this.studentId = studentId;
        this.email = email;
    }

    public String getRegistrationId() { return registrationId; }
    public void setRegistrationId(String registrationId) { this.registrationId = registrationId; }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}

