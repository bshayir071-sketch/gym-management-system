package com.gym.management.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.gym.management.dto.AttendanceForm;
import com.gym.management.service.AttendanceService;

import jakarta.validation.Valid;

@Controller
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @GetMapping("/attendance")
    public String listAttendance(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "false") boolean today,
            Model model) {

        model.addAttribute("attendanceRecords", attendanceService.findAttendance(search, today));
        model.addAttribute("search", search == null ? "" : search);
        model.addAttribute("todayOnly", today);

        return "attendance/list";
    }

    @GetMapping("/attendance/check-in")
    public String showCheckInForm(Model model) {
        if (!model.containsAttribute("attendanceForm")) {
            model.addAttribute("attendanceForm", new AttendanceForm());
        }
        return "attendance/check-in";
    }

    @PostMapping("/attendance/check-in")
    public String checkIn(
            @Valid @ModelAttribute("attendanceForm") AttendanceForm attendanceForm,
            BindingResult bindingResult,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            return "attendance/check-in";
        }

        try {
            attendanceService.checkIn(attendanceForm, principal.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Attendance recorded successfully");
            return "redirect:/attendance";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("formError", ex.getMessage());
            return "attendance/check-in";
        }
    }
}
