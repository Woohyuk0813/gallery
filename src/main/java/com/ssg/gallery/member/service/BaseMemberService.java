package com.ssg.gallery.member.service;

import com.ssg.gallery.member.entity.Member;
import com.ssg.gallery.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BaseMemberService implements MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void save(String name, String loginId, String loginPw) {
        String encodedPw = passwordEncoder.encode(loginPw);
        String role = "ROLE_USER";
        memberRepository.save(new Member(name, loginId, encodedPw, role));
    }

    @Override
    public Optional<Member> findByLoginId(String loginId) {
        return memberRepository.findByLoginId(loginId);
    }

    @Override
    public boolean isLoginIdExists(String loginId) {
        return memberRepository.existsByLoginId(loginId);
    }

    @Override
    public Member findById(Integer id) {
        return memberRepository.findById(id).orElse(null);
    }

    @Override
    public void updateMember(Integer id, String name, String loginPw) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("회원이 존재하지 않습니다. id=" + id));

        if (name != null && !name.isBlank()) {
            member.updateName(name);
        }

        if (loginPw != null && !loginPw.isBlank()) {
            String encodedPw = passwordEncoder.encode(loginPw);
            member.updatePassword(encodedPw);
        }

        memberRepository.save(member);
    }

    @Override
    public void deleteById(Integer id) {
        if (!memberRepository.existsById(id)) {
            throw new IllegalArgumentException("회원이 존재하지 않습니다. id=" + id);
        }
        memberRepository.deleteById(id);
    }

    @Override
    public void changeRole(Integer id, String role) {
        Member member = memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("회원이 존재하지 않습니다. id=" + id));
        member.updateRole(role);
        memberRepository.save(member);
    }
}
