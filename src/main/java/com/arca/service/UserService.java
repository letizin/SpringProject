package com.arca.service;

import com.arca.domain.User;
import com.arca.dto.SignupForm;
import com.arca.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public boolean isLoginIdTaken(String loginId) {
        return userMapper.countByLoginId(loginId) > 0;
    }

    public boolean isNicknameTaken(String nickname) {
        return userMapper.countByNickname(nickname) > 0;
    }

    @Transactional
    public Long signup(SignupForm form) {
        User user = new User();
        user.setLoginId(form.getLoginId());
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        user.setNickname(form.getNickname());
        user.setEmail(form.getEmail());
        user.setRole("USER");
        userMapper.insert(user);
        return user.getId();
    }
}
