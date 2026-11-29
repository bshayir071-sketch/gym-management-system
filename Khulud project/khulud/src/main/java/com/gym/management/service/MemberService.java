package com.gym.management.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.gym.management.dto.MemberForm;
import com.gym.management.entity.Member;
import com.gym.management.entity.MemberStatus;
import com.gym.management.repository.MemberRepository;

@Service
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public List<Member> findMembers(String search) {
        if (search == null || search.isBlank()) {
            return memberRepository.findAllByOrderByIdDesc();
        }

        String value = search.trim();
        return memberRepository
                .findByFullNameContainingIgnoreCaseOrMemberCodeContainingIgnoreCaseOrPhoneContainingIgnoreCaseOrderByIdDesc(
                        value, value, value);
    }

    public Member findById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Member not found"));
    }

    public Member createMember(MemberForm form) {
        Member member = new Member();
        member.setMemberCode(generateMemberCode());
        member.setFullName(form.getFullName().trim());
        member.setPhone(form.getPhone().trim());
        member.setGender(form.getGender());
        member.setDateOfBirth(form.getDateOfBirth());
        member.setRegistrationDate(LocalDate.now());
        member.setStatus(MemberStatus.ACTIVE);

        return memberRepository.save(member);
    }

    public Member updateMember(Long id, MemberForm form) {
        Member member = findById(id);
        member.setFullName(form.getFullName().trim());
        member.setPhone(form.getPhone().trim());
        member.setGender(form.getGender());
        member.setDateOfBirth(form.getDateOfBirth());

        return memberRepository.save(member);
    }

    public Member toggleStatus(Long id) {
        Member member = findById(id);

        if (member.getStatus() == MemberStatus.ACTIVE) {
            member.setStatus(MemberStatus.INACTIVE);
        } else {
            member.setStatus(MemberStatus.ACTIVE);
        }

        return memberRepository.save(member);
    }

    private String generateMemberCode() {
        String code;

        do {
            code = "MBR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (memberRepository.existsByMemberCode(code));

        return code;
    }
}
