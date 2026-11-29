package com.gym.management.controller;

import java.security.Principal;
import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.gym.management.dto.PaymentForm;
import com.gym.management.entity.Payment;
import com.gym.management.entity.PaymentMethod;
import com.gym.management.service.PaymentService;
import com.gym.management.service.SubscriptionService;

import jakarta.validation.Valid;

@Controller
public class PaymentController {

    private final PaymentService paymentService;
    private final SubscriptionService subscriptionService;

    public PaymentController(PaymentService paymentService, SubscriptionService subscriptionService) {
        this.paymentService = paymentService;
        this.subscriptionService = subscriptionService;
    }

    @GetMapping("/payments")
    public String listPayments(@RequestParam(required = false) Long memberId, Model model) {
        model.addAttribute("payments", paymentService.findPayments(memberId));
        model.addAttribute("selectedMemberId", memberId);
        return "payments/list";
    }

    @GetMapping("/payments/new")
    public String showAddForm(@RequestParam(required = false) Long subscriptionId, Model model) {
        PaymentForm form = new PaymentForm();
        form.setSubscriptionId(subscriptionId);
        form.setPaymentDate(LocalDate.now());

        if (subscriptionId != null) {
            Payment defaultPayment = new Payment();
            defaultPayment.setSubscription(subscriptionService.findById(subscriptionId));
            form.setAmount(defaultPayment.getSubscription().getPlan().getPrice());
        }

        preparePaymentForm(model);
        model.addAttribute("paymentForm", form);
        return "payments/add";
    }

    @PostMapping("/payments")
    public String recordPayment(
            @Valid @ModelAttribute("paymentForm") PaymentForm paymentForm,
            BindingResult bindingResult,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            preparePaymentForm(model);
            return "payments/add";
        }

        try {
            Payment payment = paymentService.recordPayment(paymentForm, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Payment recorded successfully");
            return "redirect:/payments/" + payment.getId();
        } catch (IllegalArgumentException ex) {
            preparePaymentForm(model);
            model.addAttribute("formError", ex.getMessage());
            return "payments/add";
        }
    }

    @GetMapping("/payments/{id}")
    public String viewPayment(@PathVariable Long id, Model model) {
        model.addAttribute("payment", paymentService.findById(id));
        return "payments/details";
    }

    private void preparePaymentForm(Model model) {
        model.addAttribute("subscriptions", subscriptionService.findSubscriptions(null));
        model.addAttribute("paymentMethods", PaymentMethod.values());
    }
}
