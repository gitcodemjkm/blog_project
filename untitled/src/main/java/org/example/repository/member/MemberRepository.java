package org.example.repository.member;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.example.entity.member.Member;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Member> findForUpdateByEmail(String email);

    Optional<Member> findByEmail(String email);
    
    Optional<Member> findByName(String name);
}
