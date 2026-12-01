package org.example.service.member;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.example.entity.member.Member;
import org.example.repository.member.MemberRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MemberService implements UserDetailsService {
    private final MemberRepository members;
    private final PasswordEncoder passwordEncoder;

    public MemberService(MemberRepository members, PasswordEncoder passwordEncoder) {
        this.members = members;
        this.passwordEncoder = passwordEncoder;
    }

    public Member register(String email, String name, String password) {
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "비밀번호는 UTF-8 기준 72바이트 이하여야 합니다.");
        }

        Member member = new Member(normalizeEmail(email), name.strip(), passwordEncoder.encode(password));
        try {
            return members.saveAndFlush(member);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 가입된 이메일입니다.", exception);
        }
    }

    public Member findByEmail(String email) {
        return members.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    @Override
    public UserDetails loadUserByUsername(String email) {
        Member member = members.findByEmail(normalizeEmail(email))
                .orElseThrow(() -> new UsernameNotFoundException("가입된 회원을 찾을 수 없습니다."));
        return User.withUsername(member.getEmail())
                .password(member.getPasswordHash())
                .roles("MEMBER")
                .build();
    }

    private String normalizeEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
}
