package com.gym.management.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.gym.management.dto.RenewalForm;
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

@Service
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final MemberRepository memberRepository;
    private final MembershipPlanRepository membershipPlanRepository;
    private final UserRepository userRepository;

    public SubscriptionService(SubscriptionRepository subscriptionRepository,
            MemberRepository memberRepository,
            MembershipPlanRepository membershipPlanRepository,
            UserRepository userRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.memberRepository = memberRepository;
        this.membershipPlanRepository = membershipPlanRepository;
        this.userRepository = userRepository;
    }

    public List<Subscription> findSubscriptions(Long memberId) {
        expireOldSubscriptions();

        if (memberId == null) {
            return subscriptionRepository.findAllByOrderByIdDesc();
        }

        return subscriptionRepository.findByMemberIdOrderByStartDateDesc(memberId);
    }

    public Subscription findById(Long id) {
        expireOldSubscriptions();

        return subscriptionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subscription not found"));
    }

    public Subscription createSubscription(SubscriptionForm form, String username) {
        Member member = findActiveMember(form.getMemberId());
        MembershipPlan plan = findActivePlan(form.getPlanId());
        User user = findUser(username);

        LocalDate endDate = form.getStartDate()
                .plusMonths(plan.getDurationMonths())
                .minusDays(1);

        Subscription subscription = new Subscription();
        subscription.setMember(member);
        subscription.setPlan(plan);
        subscription.setStartDate(form.getStartDate());
        subscription.setEndDate(endDate);
        subscription.setStatus(SubscriptionStatus.ACTIVE);
        subscription.setCreatedBy(user);

        return subscriptionRepository.save(subscription);
    }

    public Subscription renewSubscription(Long currentSubscriptionId, RenewalForm form, String username) {
        Subscription current = findById(currentSubscriptionId);
        MembershipPlan plan = findActivePlan(form.getPlanId());
        User user = findUser(username);

        if (current.getMember().getStatus() != MemberStatus.ACTIVE) {
            throw new IllegalArgumentException("The member is inactive");
        }

        if (!form.getStartDate().isAfter(current.getEndDate())) {
            throw new IllegalArgumentException("Renewal must start after the current subscription ends");
        }

        LocalDate endDate = form.getStartDate()
                .plusMonths(plan.getDurationMonths())
                .minusDays(1);

        Subscription renewed = new Subscription();
        renewed.setMember(current.getMember());
        renewed.setPlan(plan);
        renewed.setStartDate(form.getStartDate());
        renewed.setEndDate(endDate);
        renewed.setStatus(SubscriptionStatus.ACTIVE);
        renewed.setCreatedBy(user);

        return subscriptionRepository.save(renewed);
    }

    public boolean hasActiveSubscription(Long memberId) {
        LocalDate today = LocalDate.now();

        return subscriptionRepository
                .findFirstByMemberIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByEndDateDesc(
                        memberId,
                        SubscriptionStatus.ACTIVE,
                        today,
                        today)
                .isPresent();
    }

    private Member findActiveMember(Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));

        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new IllegalArgumentException("The selected member is inactive");
        }

        return member;
    }

    private MembershipPlan findActivePlan(Long planId) {
        MembershipPlan plan = membershipPlanRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Membership plan not found"));

        if (!plan.isActive()) {
            throw new IllegalArgumentException("The selected membership plan is inactive");
        }

        return plan;
    }

    private User findUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Logged in user not found"));
    }

    private void expireOldSubscriptions() {
        List<Subscription> expired = subscriptionRepository
                .findByStatusAndEndDateBefore(SubscriptionStatus.ACTIVE, LocalDate.now());

        if (expired.isEmpty()) {
            return;
        }

        for (Subscription subscription : expired) {
            subscription.setStatus(SubscriptionStatus.EXPIRED);
        }

        subscriptionRepository.saveAll(expired);
    }
}
