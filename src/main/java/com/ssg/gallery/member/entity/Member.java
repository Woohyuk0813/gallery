package com.ssg.gallery.member.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "members")
@NoArgsConstructor
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = 50, nullable = false)
    private String name;

    @Column(length = 50, nullable = false, unique = true)
    private String loginId;

    @Column(length = 100, nullable = false)
    private String loginPw;

    @Column(length = 20, nullable = false)
    private String role;  // 예: "ROLE_USER", "ROLE_ADMIN"

    @Column(updatable = false, nullable = false)
    @CreationTimestamp
    private LocalDateTime created;

    @UpdateTimestamp
    private LocalDateTime updated;

    public Member(String name, String loginId, String loginPw, String role) {
        this.name = name;
        this.loginId = loginId;
        this.loginPw = loginPw;
        this.role = role;
    }

    // TokenUtils에서 객체를 복원할 때 사용할 생성자
    public Member(Integer id, String loginId, String role) {
        this.id = id;
        this.loginId = loginId;
        this.role = role;
        this.loginPw = ""; // 인증 끝났으니 비번은 비워둠
        this.name = "";    // 토큰에 이름이 없다면 빈값 처리
    }

    // 회원 정보 수정을 위한 도메인 메소드
    public void updateName(String name) { this.name = name; }
    public void updatePassword(String encodedPw) { this.loginPw = encodedPw; }
    public void updateRole(String role) { this.role = role; }
}
