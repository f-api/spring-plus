package org.example.expert.domain.auth.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SignupRequest {

    @NotBlank @Email
    private String email;
    @NotBlank
    private String password;

    // 프로필 표시용 닉네임. 토큰에도 포함되어 컨트롤러에서 바로 사용 가능
    @NotBlank
    private String nickname;
    @NotBlank
    private String userRole;
}
