package com.gym.management.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.gym.management.dto.MembershipPlanForm;
import com.gym.management.entity.MembershipPlan;
import com.gym.management.service.MembershipPlanService;

import jakarta.validation.Valid;

@Controller
public class MembershipPlanController {

    private final MembershipPlanService membershipPlanService;

    public MembershipPlanController(MembershipPlanService membershipPlanService) {
        this.membershipPlanService = membershipPlanService;
    }

    @GetMapping("/plans")
    public String listPlans(Model model) {
        model.addAttribute("plans", membershipPlanService.findAll());
        return "memberships/plans";
    }

    @GetMapping("/plans/new")
    public String showAddForm(Model model) {
        model.addAttribute("planForm", new MembershipPlanForm());
        return "memberships/add-plan";
    }

    @PostMapping("/plans")
    public String createPlan(@Valid @ModelAttribute("planForm") MembershipPlanForm planForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "memberships/add-plan";
        }

        try {
            membershipPlanService.createPlan(planForm);
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue("name", "duplicate", ex.getMessage());
            return "memberships/add-plan";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Membership plan created successfully");
        return "redirect:/plans";
    }

    @GetMapping("/plans/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        MembershipPlan plan = membershipPlanService.findById(id);
        model.addAttribute("plan", plan);
        model.addAttribute("planForm", MembershipPlanForm.fromPlan(plan));
        return "memberships/edit-plan";
    }

    @PostMapping("/plans/{id}/edit")
    public String updatePlan(@PathVariable Long id,
            @Valid @ModelAttribute("planForm") MembershipPlanForm planForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("plan", membershipPlanService.findById(id));
            return "memberships/edit-plan";
        }

        try {
            membershipPlanService.updatePlan(id, planForm);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("plan", membershipPlanService.findById(id));
            bindingResult.rejectValue("name", "duplicate", ex.getMessage());
            return "memberships/edit-plan";
        }

        redirectAttributes.addFlashAttribute("successMessage", "Membership plan updated successfully");
        return "redirect:/plans";
    }

    @PostMapping("/plans/{id}/status")
    public String changeStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        membershipPlanService.toggleActive(id);
        redirectAttributes.addFlashAttribute("successMessage", "Membership plan status updated");
        return "redirect:/plans";
    }
}
