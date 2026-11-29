package com.gym.management;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import com.gym.management.dto.MemberForm;
import com.gym.management.entity.Member;
import com.gym.management.entity.MemberStatus;
import com.gym.management.repository.MemberRepository;
import com.gym.management.service.MemberService;

class MemberServiceTest {

    @Mock
    private MemberRepository memberRepository;

    private MemberService memberService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        memberService = new MemberService(memberRepository);
    }

    @Test
    void createMemberGeneratesCodeAndActiveStatus() {
        MemberForm form = validForm();

        when(memberRepository.existsByMemberCode(any(String.class))).thenReturn(false);
        when(memberRepository.save(any(Member.class))).thenAnswer(invocation -> {
            Member member = invocation.getArgument(0);
            member.setId(1L);
            return member;
        });

        Member saved = memberService.createMember(form);

        assertNotNull(saved.getMemberCode());
        assertTrue(saved.getMemberCode().startsWith("MBR-"));
        assertEquals(MemberStatus.ACTIVE, saved.getStatus());
        assertEquals(LocalDate.now(), saved.getRegistrationDate());
    }

    @Test
    void updateMemberKeepsCodeAndRegistrationDate() {
        Member member = new Member();
        member.setId(1L);
        member.setMemberCode("MBR-ABC12345");
        member.setFullName("Old Name");
        member.setPhone("0500000000");
        member.setGender("MALE");
        member.setDateOfBirth(LocalDate.of(2000, 1, 1));
        member.setRegistrationDate(LocalDate.of(2026, 11, 1));
        member.setStatus(MemberStatus.ACTIVE);

        MemberForm form = validForm();
        form.setFullName("Updated Name");

        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(memberRepository.save(any(Member.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Member updated = memberService.updateMember(1L, form);

        assertEquals("Updated Name", updated.getFullName());
        assertEquals("MBR-ABC12345", updated.getMemberCode());
        assertEquals(LocalDate.of(2026, 11, 1), updated.getRegistrationDate());
    }

    @Test
    void toggleStatusChangesActiveMemberToInactive() {
        Member member = new Member();
        member.setId(1L);
        member.setStatus(MemberStatus.ACTIVE);

        when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
        when(memberRepository.save(any(Member.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Member updated = memberService.toggleStatus(1L);

        assertEquals(MemberStatus.INACTIVE, updated.getStatus());
        verify(memberRepository).save(member);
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
