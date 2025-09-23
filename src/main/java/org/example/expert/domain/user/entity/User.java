package org.example.expert.domain.user.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.expert.domain.common.dto.AuthUser;
import org.example.expert.domain.common.entity.Timestamped;
import org.example.expert.domain.user.enums.UserRole;

@Getter
@Entity
@NoArgsConstructor
@Table(name = "users")
public class User extends Timestamped {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true)
    private String email;
    private String password;
    private String nickname;        // 표시 이름(닉네임). 토큰 및 컨텍스트로 전달되어 UI/로그에 활용

    @Enumerated(EnumType.STRING)
    private UserRole userRole;

    // 회원 가입 시 사용되는 생성자 (닉네임 포함)
    public User(String email, String password, String nickname, UserRole userRole) {
        this.email = email;
        this.password = password;
        this.nickname = nickname;
        this.userRole = userRole;
    }

    // 인증 컨텍스트(AuthUser)로부터 엔터티를 재구성할 때 사용
    private User(Long id, String email, String nickname, UserRole userRole) {
        this.id = id;
        this.email = email;
        this.nickname = nickname;
        this.userRole = userRole;
    }

    public static User fromAuthUser(AuthUser authUser) {
        // 컨텍스트에 포함된 nickname 을 보존하여 추후 표시 일관성 유지
        return new User(
                authUser.getId(),
                authUser.getEmail(),
                authUser.getNickname(),
                authUser.getUserRole()
        );
    }

    public void changePassword(String password) {
        this.password = password;
    }

    public void updateRole(UserRole userRole) {
        this.userRole = userRole;
    }
}
