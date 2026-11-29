package com.gym.management;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.gym.management.dto.SubscriptionForm;
import com.gym.management.entity.Member;
import com.gym.management.entity.MemberStatus;
import com.gym.management.entity.MembershipPlan;
import com.gym.management.entity.Subscription;
import com.gym.management.entity.SubscriptionStatus;
import com.gym.management.entity.User;
import com.gym.management.repository.MemberRepository;
import com.gym.management.repository.MembershipPlanRepository;
import com.gym.management.repository.SubscriptionRepository;
import com.gym.management.repository.UserRepository;
import com.gym.management.service.SubscriptionService;

class SubscriptionServiceTest {

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private MembershipPlanRepository membershipPlanRepository;

    @Mock
    private UserRepository userRepository;

    private SubscriptionService subscriptionService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        subscriptionService = new SubscriptionService(
                subscriptionRepository,
                memberRepository,
                membershipPlanRepository,
                userRepository);
    }

    @Test
    void createSubscriptionCalculatesEndDate() {
        Member member = activeMember();
        MembershipPlan plan = activePlan();
        User user = new User();
        user.setId(1L);

        SubscriptionForm form = new SubscriptionForm();
        form.setMemberId(10L);
        form.setPlanId(20L);
        form.setStartDate(LocalDate.of(2026, 12, 1));

        when(memberRepository.findById(10L)).thenReturn(Optional.of(member));
        when(membershipPlanRepository.findById(20L)).thenReturn(Optional.of(plan));
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));
        when(subscriptionRepository.save(any(Subscription.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Subscription saved = subscriptionService.createSubscription(form, "admin");

        assertEquals(LocalDate.of(2026, 12, 1), saved.getStartDate());
        assertEquals(LocalDate.of(2027, 2, 28), saved.getEndDate());
        assertEquals(SubscriptionStatus.ACTIVE, saved.getStatus());
    }

    @Test
    void inactiveMemberCannotReceiveSubscription() {
        Member member = activeMember();
        member.setStatus(MemberStatus.INACTIVE);

        SubscriptionForm form = new SubscriptionForm();
        form.setMemberId(10L);
        form.setPlanId(20L);
        form.setStartDate(LocalDate.of(2026, 12, 1));

        when(memberRepository.findById(10L)).thenReturn(Optional.of(member));

        assertThrows(IllegalArgumentException.class,
                () -> subscriptionService.createSubscription(form, "admin"));
    }

    private Member activeMember() {
        Member member = new Member();
        member.setId(10L);
        member.setStatus(MemberStatus.ACTIVE);
        return member;
    }

    private MembershipPlan activePlan() {
        MembershipPlan plan = new MembershipPlan();
        plan.setId(20L);
        plan.setName("3 Months");
        plan.setDurationMonths(3);
        plan.setPrice(new BigDecimal("350.00"));
        plan.setActive(true);
        return plan;
    }
}
