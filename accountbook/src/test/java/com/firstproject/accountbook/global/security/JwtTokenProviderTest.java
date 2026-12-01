package com.firstproject.accountbook.global.security;

import com.firstproject.accountbook.domain.user.entity.User;
import com.firstproject.accountbook.domain.user.repository.UserRepository;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class JwtTokenProviderTest {

    private static final String TEST_SECRET = "test-jwt-secret-key-for-accountbook-project-256bit-minimum";

    @Mock
    private UserRepository userRepository;

    private JwtTokenProvider jwtTokenProvider;

    @BeforeEach
    void setUp() {
        CustomUserDetailsService userDetailsService = new CustomUserDetailsService(userRepository);
        jwtTokenProvider = new JwtTokenProvider(TEST_SECRET, 3600_000L, 604800_000L, userDetailsService);
    }

    @Test
    @DisplayName("Access Token과 Refresh Token을 생성하고 클레임을 검증한다")
    void createAndValidateTokens() {
        String accessToken = jwtTokenProvider.createAccessToken(1L, "user@example.com");
        String refreshToken = jwtTokenProvider.createRefreshToken(1L, "user@example.com");

        assertThat(jwtTokenProvider.validateToken(accessToken)).isTrue();
        assertThat(jwtTokenProvider.isAccessToken(accessToken)).isTrue();
        assertThat(jwtTokenProvider.isRefreshToken(accessToken)).isFalse();
        assertThat(jwtTokenProvider.getUserId(accessToken)).isEqualTo(1L);
        assertThat(jwtTokenProvider.getEmail(accessToken)).isEqualTo("user@example.com");

        assertThat(jwtTokenProvider.validateToken(refreshToken)).isTrue();
        assertThat(jwtTokenProvider.isRefreshToken(refreshToken)).isTrue();
        assertThat(jwtTokenProvider.isAccessToken(refreshToken)).isFalse();
    }

    @Test
    @DisplayName("만료된 토큰 검증 시 ExpiredJwtException이 발생한다")
    void expiredTokenThrowsException() {
        CustomUserDetailsService userDetailsService = new CustomUserDetailsService(userRepository);
        JwtTokenProvider expiredProvider = new JwtTokenProvider(TEST_SECRET, -1000L, -1000L, userDetailsService);

        String expiredToken = expiredProvider.createAccessToken(1L, "user@example.com");

        assertThatThrownBy(() -> jwtTokenProvider.validateToken(expiredToken))
                .isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    @DisplayName("위조되거나 잘못된 형식의 토큰은 false를 반환한다")
    void invalidTokenReturnsFalse() {
        assertThat(jwtTokenProvider.validateToken("invalid.jwt.token")).isFalse();
    }

    @Test
    @DisplayName("유효한 토큰으로 Authentication 객체를 생성한다")
    void getAuthenticationFromToken() {
        User user = User.builder()
                .id(1L)
                .email("user@example.com")
                .password("encoded")
                .phoneNumber("010-1234-5678")
                .name("테스터")
                .build();
        given(userRepository.findByEmail("user@example.com")).willReturn(Optional.of(user));

        String accessToken = jwtTokenProvider.createAccessToken(1L, "user@example.com");
        Authentication authentication = jwtTokenProvider.getAuthentication(accessToken);

        assertThat(authentication.getPrincipal()).isInstanceOf(CustomUserDetails.class);
        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        assertThat(principal.getUserId()).isEqualTo(1L);
        assertThat(principal.getEmail()).isEqualTo("user@example.com");
    }
}
