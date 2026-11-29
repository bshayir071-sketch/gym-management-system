package com.gym.management;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.gym.management.dto.MembershipPlanForm;
import com.gym.management.entity.MembershipPlan;
import com.gym.management.repository.MembershipPlanRepository;
import com.gym.management.service.MembershipPlanService;

class MembershipPlanServiceTest {

    @Mock
    private MembershipPlanRepository membershipPlanRepository;

    private MembershipPlanService membershipPlanService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        membershipPlanService = new MembershipPlanService(membershipPlanRepository);
    }

    @Test
    void createPlanCreatesActiveMembershipPlan() {
        MembershipPlanForm form = new MembershipPlanForm();
        form.setName("Monthly");
        form.setDurationMonths(1);
        form.setPrice(new BigDecimal("150.00"));

        when(membershipPlanRepository.findByNameIgnoreCase("Monthly")).thenReturn(Optional.empty());
        when(membershipPlanRepository.save(any(MembershipPlan.class))).thenAnswer(invocation -> {
            MembershipPlan plan = invocation.getArgument(0);
            plan.setId(1L);
            return plan;
        });

        MembershipPlan saved = membershipPlanService.createPlan(form);

        assertEquals("Monthly", saved.getName());
        assertEquals(1, saved.getDurationMonths());
        assertEquals(new BigDecimal("150.00"), saved.getPrice());
        assertTrue(saved.isActive());
    }
}
