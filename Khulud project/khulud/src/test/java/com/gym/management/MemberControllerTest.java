package com.gym.management;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import com.gym.management.controller.MemberController;
import com.gym.management.dto.MemberForm;
import com.gym.management.entity.Member;
import com.gym.management.service.MemberService;

class MemberControllerTest {

    @Mock
    private MemberService memberService;

    private MemberController memberController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        memberController = new MemberController(memberService);
    }

    @Test
    void membersPageUsesMemberListView() {
        when(memberService.findMembers("sara")).thenReturn(List.of());

        ExtendedModelMap model = new ExtendedModelMap();
        String view = memberController.listMembers("sara", model);

        assertEquals("members/list", view);
        assertEquals("sara", model.get("search"));
        verify(memberService).findMembers("sara");
    }

    @Test
    void validMemberFormCreatesMemberAndRedirectsToDetails() {
        MemberForm form = validForm();
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(form, "memberForm");

        Member member = new Member();
        member.setId(7L);

        when(memberService.createMember(form)).thenReturn(member);

        String view = memberController.createMember(
                form,
                bindingResult,
                new RedirectAttributesModelMap());

        assertEquals("redirect:/members/7", view);
        verify(memberService).createMember(form);
    }

    @Test
    void invalidMemberFormReturnsToAddPage() {
        MemberForm form = new MemberForm();
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(form, "memberForm");
        bindingResult.rejectValue("fullName", "required", "Full name is required");

        String view = memberController.createMember(
                form,
                bindingResult,
                new RedirectAttributesModelMap());

        assertEquals("members/add", view);
        verify(memberService, never()).createMember(form);
    }

    private MemberForm validForm() {
        MemberForm form = new MemberForm();
        form.setFullName("Sara Ahmed");
        form.setPhone("0501234567");
        form.setGender("FEMALE");
        form.setDateOfBirth(LocalDate.of(2001, 5, 10));
        return form;
    }
}
