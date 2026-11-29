package com.gym.management;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.gym.management.dto.DashboardStats;
import com.gym.management.entity.Subscription;
import com.gym.management.entity.SubscriptionStatus;
import com.gym.management.repository.AttendanceRepository;
import com.gym.management.repository.MemberRepository;
import com.gym.management.repository.PaymentRepository;
import com.gym.management.service.DashboardService;
import com.gym.management.service.SubscriptionService;

class DashboardServiceTest {

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private SubscriptionService subscriptionService;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private AttendanceRepository attendanceRepository;

    private DashboardService dashboardService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        dashboardService = new DashboardService(
                memberRepository,
                subscriptionService,
                paymentRepository,
                attendanceRepository);
    }

    @Test
    void dashboardReturnsDatabaseCounts() {
        LocalDate today = LocalDate.now();

        Subscription active = subscription(
                SubscriptionStatus.ACTIVE,
                today.minusDays(2),
                today.plusDays(20));

        Subscription expired = subscription(
                SubscriptionStatus.EXPIRED,
                today.minusMonths(2),
                today.minusDays(1));

        when(memberRepository.count()).thenReturn(12L);
        when(subscriptionService.findSubscriptions(null)).thenReturn(List.of(active, expired));
        when(attendanceRepository.countByCheckInTimeBetween(
                any(LocalDateTime.class),
                any(LocalDateTime.class))).thenReturn(7L);
        when(paymentRepository.count()).thenReturn(9L);

        DashboardStats stats = dashboardService.getStats();

        assertEquals(12L, stats.getTotalMembers());
        assertEquals(1L, stats.getActiveMemberships());
        assertEquals(1L, stats.getExpiredMemberships());
        assertEquals(7L, stats.getTodaysAttendance());
        assertEquals(9L, stats.getTotalPayments());
    }

    private Subscription subscription(
            SubscriptionStatus status,
            LocalDate start,
            LocalDate end) {

        Subscription subscription = new Subscription();
        subscription.setStatus(status);
        subscription.setStartDate(start);
        subscription.setEndDate(end);
        return subscription;
    }
}
