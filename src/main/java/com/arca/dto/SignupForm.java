package com.arca.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SignupForm {

    @NotBlank(message = "아이디를 입력하세요")
    @Size(min = 4, max = 20, message = "아이디는 4~20자입니다")
    private String loginId;

    @NotBlank(message = "비밀번호를 입력하세요")
    @Size(min = 4, max = 50, message = "비밀번호는 4자 이상입니다")
    private String password;

    @NotBlank(message = "닉네임을 입력하세요")
    @Size(min = 2, max = 20, message = "닉네임은 2~20자입니다")
    private String nickname;

    @Email(message = "이메일 형식이 올바르지 않습니다")
    private String email;
}
