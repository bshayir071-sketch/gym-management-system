package com.gym.management.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gym.management.entity.Attendance;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findAllByOrderByCheckInTimeDesc();

    List<Attendance> findByCheckInTimeBetweenOrderByCheckInTimeDesc(
            LocalDateTime start,
            LocalDateTime end);

    List<Attendance> findByMemberFullNameContainingIgnoreCaseOrMemberMemberCodeContainingIgnoreCaseOrderByCheckInTimeDesc(
            String fullName,
            String memberCode);

    boolean existsByMemberIdAndCheckInTimeBetween(
            Long memberId,
            LocalDateTime start,
            LocalDateTime end);

    long countByCheckInTimeBetween(
            LocalDateTime start,
            LocalDateTime end);
}
