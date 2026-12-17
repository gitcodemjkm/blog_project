package org.example.controller.member;

import jakarta.validation.Valid;
import java.security.Principal;
import org.example.dto.member.MemberRegistrationRequest;
import org.example.dto.member.MemberResponse;
import org.example.entity.member.Member;
import org.example.service.member.MemberService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members")
public class MemberController {
    private final MemberService members;

    public MemberController(MemberService members) {
        this.members = members;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse register(@Valid @RequestBody MemberRegistrationRequest request) {
        Member member = members.register(request.email(), request.name(), request.password());
        return toResponse(member);
    }

    @GetMapping("/me")
    public MemberResponse me(Principal principal) {
        return toResponse(members.findByEmail(principal.getName()));
    }

    private MemberResponse toResponse(Member member) {
        return new MemberResponse(member.getId(), member.getEmail(), member.getName());
    }
}
