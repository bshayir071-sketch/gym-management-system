package com.gym.management.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.gym.management.dto.MembershipPlanForm;
import com.gym.management.entity.MembershipPlan;
import com.gym.management.repository.MembershipPlanRepository;

@Service
public class MembershipPlanService {

    private final MembershipPlanRepository membershipPlanRepository;

    public MembershipPlanService(MembershipPlanRepository membershipPlanRepository) {
        this.membershipPlanRepository = membershipPlanRepository;
    }

    public List<MembershipPlan> findAll() {
        return membershipPlanRepository.findAllByOrderByDurationMonthsAsc();
    }

    public List<MembershipPlan> findActivePlans() {
        return membershipPlanRepository.findByActiveTrueOrderByDurationMonthsAsc();
    }

    public MembershipPlan findById(Long id) {
        return membershipPlanRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Membership plan not found"));
    }

    public MembershipPlan createPlan(MembershipPlanForm form) {
        validateName(form.getName(), null);

        MembershipPlan plan = new MembershipPlan();
        plan.setName(form.getName().trim());
        plan.setDurationMonths(form.getDurationMonths());
        plan.setPrice(form.getPrice());
        plan.setActive(true);

        return membershipPlanRepository.save(plan);
    }

    public MembershipPlan updatePlan(Long id, MembershipPlanForm form) {
        MembershipPlan plan = findById(id);
        validateName(form.getName(), id);

        plan.setName(form.getName().trim());
        plan.setDurationMonths(form.getDurationMonths());
        plan.setPrice(form.getPrice());

        return membershipPlanRepository.save(plan);
    }

    public MembershipPlan toggleActive(Long id) {
        MembershipPlan plan = findById(id);
        plan.setActive(!plan.isActive());
        return membershipPlanRepository.save(plan);
    }

    private void validateName(String name, Long currentPlanId) {
        membershipPlanRepository.findByNameIgnoreCase(name.trim()).ifPresent(existing -> {
            if (currentPlanId == null || !existing.getId().equals(currentPlanId)) {
                throw new IllegalArgumentException("A membership plan with this name already exists");
            }
        });
    }
}
