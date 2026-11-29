package com.gym.management.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.gym.management.dto.PaymentForm;
import com.gym.management.dto.PaymentResponse;
import com.gym.management.entity.Payment;
import com.gym.management.entity.Subscription;
import com.gym.management.entity.User;
import com.gym.management.repository.PaymentRepository;
import com.gym.management.repository.SubscriptionRepository;
import com.gym.management.repository.UserRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;

    public PaymentService(PaymentRepository paymentRepository,
            SubscriptionRepository subscriptionRepository,
            UserRepository userRepository) {
        this.paymentRepository = paymentRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
    }

    public List<Payment> findPayments(Long memberId) {
        if (memberId == null) {
            return paymentRepository.findAllByOrderByPaymentDateDescIdDesc();
        }

        return paymentRepository.findBySubscriptionMemberIdOrderByPaymentDateDescIdDesc(memberId);
    }

    public Payment findById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
    }

    public List<PaymentResponse> findPaymentResponsesByMember(Long memberId) {
        return paymentRepository.findBySubscriptionMemberIdOrderByPaymentDateDescIdDesc(memberId)
                .stream()
                .map(PaymentResponse::fromPayment)
                .toList();
    }

    public Payment recordPayment(PaymentForm form, String username) {
        if (form.getAmount() == null || form.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than zero");
        }

        if (form.getPaymentDate() == null || form.getPaymentDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Payment date cannot be in the future");
        }

        if (form.getPaymentMethod() == null) {
            throw new IllegalArgumentException("Payment method is required");
        }

        Subscription subscription = subscriptionRepository.findById(form.getSubscriptionId())
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found"));

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Logged in user not found"));

        Payment payment = new Payment();
        payment.setSubscription(subscription);
        payment.setAmount(form.getAmount());
        payment.setPaymentMethod(form.getPaymentMethod());
        payment.setPaymentDate(form.getPaymentDate());
        payment.setRecordedBy(user);

        return paymentRepository.save(payment);
    }
}
