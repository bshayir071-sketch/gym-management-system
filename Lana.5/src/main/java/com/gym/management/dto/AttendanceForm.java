package com.gym.management.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AttendanceForm {

    @NotBlank(message = "Member code is required")
    @Size(max = 30, message = "Member code is too long")
    private String memberCode;

    public AttendanceForm() {
    }

    public String getMemberCode() {
        return memberCode;
    }

    public void setMemberCode(String memberCode) {
        this.memberCode = memberCode;
    }
}
