package com.arca.config;

import com.arca.domain.User;
import java.util.Map;
import org.springframework.security.oauth2.core.user.OAuth2User;

/**
 * 카카오 OAuth2 로그인 사용자.
 * CustomUserDetails를 상속하므로 @AuthenticationPrincipal CustomUserDetails 로 동일하게 사용 가능.
 */
public class CustomOAuth2User extends CustomUserDetails implements OAuth2User {

    private final Map<String, Object> attributes;

    public CustomOAuth2User(User user, Map<String, Object> attributes) {
        super(user);
        this.attributes = attributes;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public String getName() {
        return String.valueOf(attributes.get("id"));
    }
}
