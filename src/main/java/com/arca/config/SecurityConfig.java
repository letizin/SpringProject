package com.arca.config;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           CustomOAuth2UserService oAuth2UserService) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // forward(JSP 뷰)/error 디스패치는 인증 검사 제외 → 무한 리다이렉트 방지
                .dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
                // 정적 리소스 / 목록·상세 조회는 누구나
                .requestMatchers("/css/**", "/js/**", "/img/**", "/upload/**", "/models/**").permitAll()
                .requestMatchers("/", "/login", "/signup", "/error", "/channels").permitAll()
                .requestMatchers("/check/**").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/users/**").permitAll()
                // OAuth2(카카오) 인가/콜백 엔드포인트
                .requestMatchers("/oauth2/**", "/login/oauth2/**").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/b/**").permitAll()
                // 추천/비추천 AJAX: 컨트롤러에서 비로그인 시 401 직접 반환 (리다이렉트 방지)
                .requestMatchers("/posts/*/vote", "/posts/*/report", "/comments/*/like").permitAll()
                // 얼굴 로그인은 비로그인 상태에서 호출 (등록은 인증 필요 → anyRequest)
                .requestMatchers("/face/login").permitAll()
                // 관리자 페이지는 ADMIN 전용
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // 글쓰기/댓글/추천 등 쓰기 동작은 로그인 필요
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("loginId")
                .passwordParameter("password")
                .defaultSuccessUrl("/", false)
                .failureUrl("/login?error")
                .permitAll()
            )
            // 카카오 소셜 로그인
            .oauth2Login(oauth -> oauth
                .loginPage("/login")
                .userInfoEndpoint(u -> u.userService(oAuth2UserService))
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error")
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/")
                .permitAll()
            )
            // 학습 편의를 위해 CSRF는 그대로 두되, AJAX 토큰 처리 전까지 무난하게 동작하도록 설정
            .csrf(csrf -> csrf.disable());

        return http.build();
    }
}
