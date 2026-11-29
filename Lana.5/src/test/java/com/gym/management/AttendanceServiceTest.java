package com.gym.management;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.gym.management.dto.AttendanceForm;
import com.gym.management.entity.Attendance;
import com.gym.management.entity.Member;
import com.gym.management.entity.MemberStatus;
import com.gym.management.entity.User;
import com.gym.management.repository.AttendanceRepository;
import com.gym.management.repository.UserRepository;
import com.gym.management.service.AttendanceService;
import com.gym.management.service.MemberService;
import com.gym.management.service.SubscriptionService;

class AttendanceServiceTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private MemberService memberService;

    @Mock
    private SubscriptionService subscriptionService;

    @Mock
    private UserRepository userRepository;

    private AttendanceService attendanceService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        attendanceService = new AttendanceService(
                attendanceRepository,
                memberService,
                subscriptionService,
                userRepository);
    }

    @Test
    void validMemberCanCheckIn() {
        Member member = member(MemberStatus.ACTIVE);
        User user = new User();
        user.setId(1L);

        when(memberService.findMembers("MBR-TEST")).thenReturn(List.of(member));
        when(subscriptionService.hasActiveSubscription(10L)).thenReturn(true);
        when(attendanceRepository.existsByMemberIdAndCheckInTimeBetween(
                any(Long.class),
                any(LocalDateTime.class),
                any(LocalDateTime.class))).thenReturn(false);
        when(userRepository.findByUsername("reception")).thenReturn(Optional.of(user));
        when(attendanceRepository.save(any(Attendance.class))).thenAnswer(invocation -> {
            Attendance attendance = invocation.getArgument(0);
            attendance.setId(1L);
            return attendance;
        });

        Attendance saved = attendanceService.checkIn(form("MBR-TEST"), "reception");

        assertEquals(member, saved.getMember());
        assertEquals(user, saved.getRecordedBy());
    }

    @Test
    void expiredMembershipIsRejected() {
        Member member = member(MemberStatus.ACTIVE);

        when(memberService.findMembers("MBR-TEST")).thenReturn(List.of(member));
        when(subscriptionService.hasActiveSubscription(10L)).thenReturn(false);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.checkIn(form("MBR-TEST"), "reception"));

        assertEquals("Membership is expired or inactive", ex.getMessage());
    }

    @Test
    void inactiveMemberIsRejected() {
        Member member = member(MemberStatus.INACTIVE);

        when(memberService.findMembers("MBR-TEST")).thenReturn(List.of(member));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.checkIn(form("MBR-TEST"), "reception"));

        assertEquals("Member is inactive", ex.getMessage());
    }

    @Test
    void unknownMemberIsRejected() {
        when(memberService.findMembers("UNKNOWN")).thenReturn(List.of());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> attendanceService.checkIn(form("UNKNOWN"), "reception"));

        assertEquals("Member not found", ex.getMessage());
    }

    private AttendanceForm form(String code) {
        AttendanceForm form = new AttendanceForm();
        form.setMemberCode(code);
        return form;
    }

    private Member member(MemberStatus status) {
        Member member = new Member();
        member.setId(10L);
        member.setMemberCode("MBR-TEST");
        member.setStatus(status);
        return member;
    }
}
