package com.gym.management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gym.management.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findAllByOrderByPaymentDateDescIdDesc();

    List<Payment> findBySubscriptionMemberIdOrderByPaymentDateDescIdDesc(Long memberId);

    List<Payment> findBySubscriptionIdOrderByPaymentDateDescIdDesc(Long subscriptionId);
}
