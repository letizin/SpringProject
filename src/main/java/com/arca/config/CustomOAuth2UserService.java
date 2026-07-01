package com.arca.config;

import com.arca.domain.User;
import com.arca.mapper.UserMapper;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

/**
 * 카카오에서 받은 프로필로 우리 users 테이블에 계정을 만들거나 찾아 로그인 처리.
 *  - login_id = "kakao_{kakaoId}" 규칙으로 식별
 *  - 비밀번호는 랜덤(소셜 계정은 비번 로그인 안 함)
 */
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauthUser = super.loadUser(userRequest);
        String registrationId = userRequest.getClientRegistration().getRegistrationId(); // "kakao"
        Map<String, Object> attributes = oauthUser.getAttributes();

        Long kakaoId = ((Number) attributes.get("id")).longValue();
        String loginId = registrationId + "_" + kakaoId;
        String nickname = extractNickname(attributes);

        User user = userMapper.findByLoginId(loginId);
        if (user == null) {
            user = new User();
            user.setLoginId(loginId);
            user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            user.setNickname(nickname != null ? nickname : ("카카오" + kakaoId));
            user.setRole("USER");
            userMapper.insert(user);   // useGeneratedKeys 로 user.id 채워짐
        }

        return new CustomOAuth2User(user, attributes);
    }

    /** 카카오 응답에서 닉네임 추출 (properties.nickname) */
    @SuppressWarnings("unchecked")
    private String extractNickname(Map<String, Object> attributes) {
        Object props = attributes.get("properties");
        if (props instanceof Map) {
            Object nick = ((Map<String, Object>) props).get("nickname");
            if (nick != null) return nick.toString();
        }
        return null;
    }
}
