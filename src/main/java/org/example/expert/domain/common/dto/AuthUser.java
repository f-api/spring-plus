package org.example.expert.domain.common.dto;

import lombok.Getter;
import org.example.expert.domain.user.enums.UserRole;

@Getter
public class AuthUser {

    private final Long id;
    private final String email;
    private final String nickname;      // 컨트롤러/서비스 단에서 프로필 표시/로그 추적 등을 위해 사용
    private final UserRole userRole;

    public AuthUser(Long id, String email, String nickname, UserRole userRole) {
        this.id = id;
        this.email = email;
        this.nickname = nickname;       // nickname 포함 생성자
        this.userRole = userRole;
    }
}
