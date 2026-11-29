package com.gym.management.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

public class RenewalForm {

    @NotNull(message = "Membership plan is required")
    private Long planId;

    @NotNull(message = "Renewal start date is required")
    private LocalDate startDate;

    public RenewalForm() {
    }

    public Long getPlanId() {
        return planId;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
}
