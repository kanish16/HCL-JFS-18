package com.example.membersapi.service;

import com.example.membersapi.dto.MemberPatchRequest;
import com.example.membersapi.dto.MemberRequest;
import com.example.membersapi.dto.MemberResponse;
import com.example.membersapi.entity.MemberEntity;
import com.example.membersapi.exception.DuplicateEmailException;
import com.example.membersapi.exception.MemberNotFoundException;
import com.example.membersapi.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public List<MemberResponse> list() {
        return memberRepository.findAll().stream().map(this::toResponse).toList();
    }

    public MemberResponse getById(Long id) {
        return toResponse(findMember(id));
    }

    @Transactional
    public MemberResponse create(MemberRequest request) {
        if (memberRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException(request.email());
        }
        MemberEntity member = new MemberEntity();
        member.setFullName(request.fullName());
        member.setEmail(request.email());
        member.setPhone(request.phone());
        member.setMembershipType(request.membershipType());
        return toResponse(memberRepository.save(member));
    }

    @Transactional
    public MemberResponse update(Long id, MemberRequest request) {
        MemberEntity member = findMember(id);
        ensureEmailAvailable(request.email(), id);
        member.setFullName(request.fullName());
        member.setEmail(request.email());
        member.setPhone(request.phone());
        member.setMembershipType(request.membershipType());
        return toResponse(memberRepository.save(member));
    }

    @Transactional
    public MemberResponse patch(Long id, MemberPatchRequest request) {
        MemberEntity member = findMember(id);
        if (request.email() != null) {
            ensureEmailAvailable(request.email(), id);
            member.setEmail(request.email());
        }
        if (request.fullName() != null) {
            member.setFullName(request.fullName());
        }
        if (request.phone() != null) {
            member.setPhone(request.phone());
        }
        if (request.membershipType() != null) {
            member.setMembershipType(request.membershipType());
        }
        if (request.active() != null) {
            member.setActive(request.active());
        }
        return toResponse(memberRepository.save(member));
    }

    @Transactional
    public void delete(Long id) {
        memberRepository.delete(findMember(id));
    }

    private MemberEntity findMember(Long id) {
        return memberRepository.findById(id).orElseThrow(() -> new MemberNotFoundException(id));
    }

    private void ensureEmailAvailable(String email, Long id) {
        if (memberRepository.existsByEmailAndIdNot(email, id)) {
            throw new DuplicateEmailException(email);
        }
    }

    private MemberResponse toResponse(MemberEntity member) {
        return new MemberResponse(member.getId(), member.getFullName(), member.getEmail(), member.getPhone(),
                member.getMembershipType(), member.isActive(), member.getJoinedAt());
    }
}
