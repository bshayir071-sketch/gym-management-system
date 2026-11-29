package com.gym.management.dto;

import java.math.BigDecimal;

import com.gym.management.entity.MembershipPlan;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class MembershipPlanForm {

    @NotBlank(message = "Plan name is required")
    @Size(max = 80, message = "Plan name must not exceed 80 characters")
    private String name;

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least one month")
    private Integer durationMonths;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.00", inclusive = true, message = "Price cannot be negative")
    private BigDecimal price;

    public MembershipPlanForm() {
    }

    public static MembershipPlanForm fromPlan(MembershipPlan plan) {
        MembershipPlanForm form = new MembershipPlanForm();
        form.setName(plan.getName());
        form.setDurationMonths(plan.getDurationMonths());
        form.setPrice(plan.getPrice());
        return form;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getDurationMonths() {
        return durationMonths;
    }

    public void setDurationMonths(Integer durationMonths) {
        this.durationMonths = durationMonths;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
