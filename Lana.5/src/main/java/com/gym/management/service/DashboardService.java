package com.gym.management.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.gym.management.dto.DashboardStats;
import com.gym.management.entity.Subscription;
import com.gym.management.entity.SubscriptionStatus;
import com.gym.management.repository.AttendanceRepository;
import com.gym.management.repository.MemberRepository;
import com.gym.management.repository.PaymentRepository;

@Service
public class DashboardService {

    private final MemberRepository memberRepository;
    private final SubscriptionService subscriptionService;
    private final PaymentRepository paymentRepository;
    private final AttendanceRepository attendanceRepository;

    public DashboardService(MemberRepository memberRepository,
            SubscriptionService subscriptionService,
            PaymentRepository paymentRepository,
            AttendanceRepository attendanceRepository) {
        this.memberRepository = memberRepository;
        this.subscriptionService = subscriptionService;
        this.paymentRepository = paymentRepository;
        this.attendanceRepository = attendanceRepository;
    }

    public DashboardStats getStats() {
        LocalDate today = LocalDate.now();

        List<Subscription> subscriptions = subscriptionService.findSubscriptions(null);

        long activeMemberships = subscriptions.stream()
                .filter(subscription -> subscription.getStatus() == SubscriptionStatus.ACTIVE)
                .filter(subscription -> !subscription.getStartDate().isAfter(today))
                .filter(subscription -> !subscription.getEndDate().isBefore(today))
                .count();

        long expiredMemberships = subscriptions.stream()
                .filter(subscription -> subscription.getStatus() == SubscriptionStatus.EXPIRED)
                .count();

        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = start.plusDays(1);

        return new DashboardStats(
                memberRepository.count(),
                activeMemberships,
                expiredMemberships,
                attendanceRepository.countByCheckInTimeBetween(start, end),
                paymentRepository.count());
    }
}
