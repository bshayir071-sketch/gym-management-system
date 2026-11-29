package com.gym.management.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gym.management.entity.MembershipPlan;

public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, Long> {

    List<MembershipPlan> findAllByOrderByDurationMonthsAsc();

    List<MembershipPlan> findByActiveTrueOrderByDurationMonthsAsc();

    Optional<MembershipPlan> findByNameIgnoreCase(String name);
}
