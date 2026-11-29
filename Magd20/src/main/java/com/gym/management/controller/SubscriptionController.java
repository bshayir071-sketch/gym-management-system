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

import com.gym.management.dto.RenewalForm;
import com.gym.management.dto.SubscriptionForm;
import com.gym.management.entity.Subscription;
import com.gym.management.service.MemberService;
import com.gym.management.service.MembershipPlanService;
import com.gym.management.service.SubscriptionService;

import jakarta.validation.Valid;

@Controller
public class SubscriptionController {

    private final SubscriptionService subscriptionService;
    private final MemberService memberService;
    private final MembershipPlanService membershipPlanService;

    public SubscriptionController(SubscriptionService subscriptionService,
            MemberService memberService,
            MembershipPlanService membershipPlanService) {
        this.subscriptionService = subscriptionService;
        this.memberService = memberService;
        this.membershipPlanService = membershipPlanService;
    }

    @GetMapping("/subscriptions")
    public String listSubscriptions(@RequestParam(required = false) Long memberId, Model model) {
        model.addAttribute("subscriptions", subscriptionService.findSubscriptions(memberId));
        model.addAttribute("selectedMemberId", memberId);
        return "memberships/subscriptions";
    }

    @GetMapping("/subscriptions/new")
    public String showAddForm(@RequestParam(required = false) Long memberId, Model model) {
        SubscriptionForm form = new SubscriptionForm();
        form.setMemberId(memberId);
        form.setStartDate(LocalDate.now());

        prepareSubscriptionForm(model);
        model.addAttribute("subscriptionForm", form);
        return "memberships/add-subscription";
    }

    @PostMapping("/subscriptions")
    public String createSubscription(
            @Valid @ModelAttribute("subscriptionForm") SubscriptionForm subscriptionForm,
            BindingResult bindingResult,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            prepareSubscriptionForm(model);
            return "memberships/add-subscription";
        }

        try {
            Subscription subscription = subscriptionService.createSubscription(
                    subscriptionForm,
                    principal.getName());

            redirectAttributes.addFlashAttribute("successMessage", "Subscription created successfully");
            return "redirect:/subscriptions/" + subscription.getId();
        } catch (IllegalArgumentException ex) {
            prepareSubscriptionForm(model);
            model.addAttribute("formError", ex.getMessage());
            return "memberships/add-subscription";
        }
    }

    @GetMapping("/subscriptions/{id}")
    public String viewSubscription(@PathVariable Long id, Model model) {
        model.addAttribute("subscription", subscriptionService.findById(id));
        return "memberships/subscription-details";
    }

    @GetMapping("/subscriptions/{id}/renew")
    public String showRenewForm(@PathVariable Long id, Model model) {
        Subscription subscription = subscriptionService.findById(id);

        RenewalForm form = new RenewalForm();
        form.setPlanId(subscription.getPlan().getId());
        form.setStartDate(subscription.getEndDate().plusDays(1));

        model.addAttribute("subscription", subscription);
        model.addAttribute("renewalForm", form);
        model.addAttribute("plans", membershipPlanService.findActivePlans());

        return "memberships/renew";
    }

    @PostMapping("/subscriptions/{id}/renew")
    public String renewSubscription(
            @PathVariable Long id,
            @Valid @ModelAttribute("renewalForm") RenewalForm renewalForm,
            BindingResult bindingResult,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        Subscription current = subscriptionService.findById(id);

        if (bindingResult.hasErrors()) {
            model.addAttribute("subscription", current);
            model.addAttribute("plans", membershipPlanService.findActivePlans());
            return "memberships/renew";
        }

        try {
            Subscription renewed = subscriptionService.renewSubscription(
                    id,
                    renewalForm,
                    principal.getName());

            redirectAttributes.addFlashAttribute("successMessage", "Membership renewed successfully");
            return "redirect:/subscriptions/" + renewed.getId();
        } catch (IllegalArgumentException ex) {
            model.addAttribute("subscription", current);
            model.addAttribute("plans", membershipPlanService.findActivePlans());
            model.addAttribute("formError", ex.getMessage());
            return "memberships/renew";
        }
    }

    private void prepareSubscriptionForm(Model model) {
        model.addAttribute("members", memberService.findMembers(null));
        model.addAttribute("plans", membershipPlanService.findActivePlans());
    }
}
