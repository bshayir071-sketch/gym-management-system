package com.gym.management.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.gym.management.dto.MemberForm;
import com.gym.management.entity.Member;
import com.gym.management.service.MemberService;

import jakarta.validation.Valid;

@Controller
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/members")
    public String listMembers(@RequestParam(required = false) String search, Model model) {
        model.addAttribute("members", memberService.findMembers(search));
        model.addAttribute("search", search == null ? "" : search);
        return "members/list";
    }

    @GetMapping("/members/new")
    public String showAddForm(Model model) {
        model.addAttribute("memberForm", new MemberForm());
        return "members/add";
    }

    @PostMapping("/members")
    public String createMember(@Valid @ModelAttribute("memberForm") MemberForm memberForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "members/add";
        }

        Member member = memberService.createMember(memberForm);
        redirectAttributes.addFlashAttribute("successMessage", "Member registered successfully");
        return "redirect:/members/" + member.getId();
    }

    @GetMapping("/members/{id}")
    public String viewMember(@PathVariable Long id, Model model) {
        model.addAttribute("member", memberService.findById(id));
        return "members/details";
    }

    @GetMapping("/members/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Member member = memberService.findById(id);
        model.addAttribute("member", member);
        model.addAttribute("memberForm", MemberForm.fromMember(member));
        return "members/edit";
    }

    @PostMapping("/members/{id}/edit")
    public String updateMember(@PathVariable Long id,
            @Valid @ModelAttribute("memberForm") MemberForm memberForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("member", memberService.findById(id));
            return "members/edit";
        }

        memberService.updateMember(id, memberForm);
        redirectAttributes.addFlashAttribute("successMessage", "Member information updated successfully");
        return "redirect:/members/" + id;
    }

    @PostMapping("/members/{id}/status")
    public String changeStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        memberService.toggleStatus(id);
        redirectAttributes.addFlashAttribute("successMessage", "Member status updated successfully");
        return "redirect:/members/" + id;
    }
}
