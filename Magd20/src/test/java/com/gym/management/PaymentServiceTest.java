package com.gym.management;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.gym.management.dto.PaymentForm;
import com.gym.management.entity.Payment;
import com.gym.management.entity.PaymentMethod;
import com.gym.management.entity.Subscription;
import com.gym.management.entity.User;
import com.gym.management.repository.PaymentRepository;
import com.gym.management.repository.SubscriptionRepository;
import com.gym.management.repository.UserRepository;
import com.gym.management.service.PaymentService;

class PaymentServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private SubscriptionRepository subscriptionRepository;

    @Mock
    private UserRepository userRepository;

    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        paymentService = new PaymentService(paymentRepository, subscriptionRepository, userRepository);
    }

    @Test
    void validPaymentIsSaved() {
        PaymentForm form = validForm();
        Subscription subscription = new Subscription();
        subscription.setId(5L);

        User user = new User();
        user.setId(1L);

        when(subscriptionRepository.findById(5L)).thenReturn(Optional.of(subscription));
        when(userRepository.findByUsername("reception")).thenReturn(Optional.of(user));
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> {
            Payment payment = invocation.getArgument(0);
            payment.setId(1L);
            return payment;
        });

        Payment saved = paymentService.recordPayment(form, "reception");

        assertEquals(new BigDecimal("150.00"), saved.getAmount());
        assertEquals(PaymentMethod.CASH, saved.getPaymentMethod());
        assertEquals(subscription, saved.getSubscription());
    }

    @Test
    void negativePaymentIsRejected() {
        PaymentForm form = validForm();
        form.setAmount(new BigDecimal("-10.00"));

        assertThrows(IllegalArgumentException.class,
                () -> paymentService.recordPayment(form, "reception"));
    }

    private PaymentForm validForm() {
        PaymentForm form = new PaymentForm();
        form.setSubscriptionId(5L);
        form.setAmount(new BigDecimal("150.00"));
        form.setPaymentMethod(PaymentMethod.CASH);
        form.setPaymentDate(LocalDate.now());
        return form;
    }
}
