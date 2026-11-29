package com.gym.management.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.gym.management.dto.PaymentResponse;
import com.gym.management.service.PaymentService;

@RestController
@RequestMapping("/api")
public class PaymentApiController {

    private final PaymentService paymentService;

    public PaymentApiController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/members/{memberId}/payments")
    public List<PaymentResponse> getMemberPayments(@PathVariable Long memberId) {
        return paymentService.findPaymentResponsesByMember(memberId);
    }
}
