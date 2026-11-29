package com.gym.management.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.gym.management.entity.Member;

public interface MemberRepository extends JpaRepository<Member, Long> {

    List<Member> findAllByOrderByIdDesc();

    List<Member> findByFullNameContainingIgnoreCaseOrMemberCodeContainingIgnoreCaseOrPhoneContainingIgnoreCaseOrderByIdDesc(
            String fullName, String memberCode, String phone);

    boolean existsByMemberCode(String memberCode);
}
