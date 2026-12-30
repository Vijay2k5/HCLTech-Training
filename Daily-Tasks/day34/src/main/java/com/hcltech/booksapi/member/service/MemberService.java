package com.hcltech.booksapi.member.service;

import com.hcltech.booksapi.member.dto.MemberRequestDto;
import com.hcltech.booksapi.member.dto.MemberResponseDto;
import com.hcltech.booksapi.member.model.Member;
import com.hcltech.booksapi.member.repository.MemberRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class MemberService {

    private final MemberRepository repository;

    public MemberService(MemberRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public MemberResponseDto create(MemberRequestDto request) {
        String email = normalizeEmail(request.email());
        ensureEmailAvailable(email, null);
        Member member = new Member(request.name().strip(), email, request.membershipType().strip());
        return toResponse(repository.saveAndFlush(member));
    }

    @Transactional(readOnly = true)
    public Page<MemberResponseDto> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public MemberResponseDto findById(Long id) {
        return toResponse(getMember(id));
    }

    @Transactional
    public MemberResponseDto replace(Long id, MemberRequestDto request) {
        Member member = getMember(id);
        String email = normalizeEmail(request.email());
        ensureEmailAvailable(email, id);
        member.setName(request.name().strip());
        member.setEmail(email);
        member.setMembershipType(request.membershipType().strip());
        return toResponse(repository.saveAndFlush(member));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getMember(id));
    }

    private Member getMember(Long id) {
        return repository.findById(id).orElseThrow(() -> new MemberNotFoundException(id));
    }

    private void ensureEmailAvailable(String email, Long currentMemberId) {
        boolean alreadyUsed = currentMemberId == null
                ? repository.existsByEmailIgnoreCase(email)
                : repository.existsByEmailIgnoreCaseAndIdNot(email, currentMemberId);
        if (alreadyUsed) {
            throw new DuplicateMemberEmailException(email);
        }
    }

    private String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    private MemberResponseDto toResponse(Member member) {
        return new MemberResponseDto(
                member.getId(),
                member.getName(),
                member.getEmail(),
                member.getMembershipType());
    }
}
