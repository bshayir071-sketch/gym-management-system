package com.gym.management.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.gym.management.dto.AttendanceForm;
import com.gym.management.entity.Attendance;
import com.gym.management.entity.Member;
import com.gym.management.entity.MemberStatus;
import com.gym.management.entity.User;
import com.gym.management.repository.AttendanceRepository;
import com.gym.management.repository.UserRepository;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final MemberService memberService;
    private final SubscriptionService subscriptionService;
    private final UserRepository userRepository;

    public AttendanceService(AttendanceRepository attendanceRepository,
            MemberService memberService,
            SubscriptionService subscriptionService,
            UserRepository userRepository) {
        this.attendanceRepository = attendanceRepository;
        this.memberService = memberService;
        this.subscriptionService = subscriptionService;
        this.userRepository = userRepository;
    }

    public List<Attendance> findAttendance(String search, boolean todayOnly) {
        if (todayOnly) {
            LocalDateTime start = LocalDate.now().atStartOfDay();
            LocalDateTime end = start.plusDays(1);
            return attendanceRepository.findByCheckInTimeBetweenOrderByCheckInTimeDesc(start, end);
        }

        if (search != null && !search.isBlank()) {
            String value = search.trim();
            return attendanceRepository
                    .findByMemberFullNameContainingIgnoreCaseOrMemberMemberCodeContainingIgnoreCaseOrderByCheckInTimeDesc(
                            value,
                            value);
        }

        return attendanceRepository.findAllByOrderByCheckInTimeDesc();
    }

    public Attendance checkIn(AttendanceForm form, String username) {
        Member member = findMemberByCode(form.getMemberCode());

        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new IllegalArgumentException("Member is inactive");
        }

        if (!subscriptionService.hasActiveSubscription(member.getId())) {
            throw new IllegalArgumentException("Membership is expired or inactive");
        }

        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);

        if (attendanceRepository.existsByMemberIdAndCheckInTimeBetween(member.getId(), start, end)) {
            throw new IllegalArgumentException("Attendance has already been recorded for this member today");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Logged in user not found"));

        Attendance attendance = new Attendance();
        attendance.setMember(member);
        attendance.setCheckInTime(LocalDateTime.now());
        attendance.setRecordedBy(user);

        return attendanceRepository.save(attendance);
    }

    private Member findMemberByCode(String memberCode) {
        String value = memberCode.trim();

        return memberService.findMembers(value)
                .stream()
                .filter(member -> member.getMemberCode().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));
    }
}
