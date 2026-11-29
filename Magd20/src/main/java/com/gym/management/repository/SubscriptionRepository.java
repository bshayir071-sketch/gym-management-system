package com.gym.management.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gym.management.entity.Subscription;
import com.gym.management.entity.SubscriptionStatus;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findAllByOrderByIdDesc();

    List<Subscription> findByMemberIdOrderByStartDateDesc(Long memberId);

    List<Subscription> findByStatusAndEndDateBefore(SubscriptionStatus status, LocalDate date);

    Optional<Subscription> findFirstByMemberIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByEndDateDesc(
            Long memberId,
            SubscriptionStatus status,
            LocalDate startDate,
            LocalDate endDate);
}
