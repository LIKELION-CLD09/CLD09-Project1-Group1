package com.firstproject.accountbook.global.common;

import com.firstproject.accountbook.domain.user.entity.User;
import com.firstproject.accountbook.domain.user.repository.UserRepository;
import com.firstproject.accountbook.global.config.SecurityConfig;
import com.firstproject.accountbook.global.config.SwaggerConfig;
import com.firstproject.accountbook.global.exception.BusinessException;
import com.firstproject.accountbook.global.exception.ErrorCode;
import com.firstproject.accountbook.global.exception.GlobalExceptionHandler;
import com.firstproject.accountbook.global.security.CustomUserDetails;
import com.firstproject.accountbook.global.security.CustomUserDetailsService;
import com.firstproject.accountbook.global.security.JwtAccessDeniedHandler;
import com.firstproject.accountbook.global.security.JwtAuthenticationEntryPoint;
import com.firstproject.accountbook.global.security.JwtTokenProvider;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springdoc.core.configuration.SpringDocConfiguration;
import org.springdoc.core.properties.SpringDocConfigProperties;
import org.springdoc.webmvc.core.configuration.SpringDocWebMvcConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = GlobalExceptionAndSecurityTest.TestController.class)
// MVC 슬라이스 테스트에서 OpenAPI 문서 생성에 필요한 자동 설정을 활성화
@ImportAutoConfiguration({SpringDocConfiguration.class, SpringDocConfigProperties.class, SpringDocWebMvcConfiguration.class})
@Import({
        SecurityConfig.class,
        SwaggerConfig.class,
        JwtTokenProvider.class,
        JwtAuthenticationEntryPoint.class,
        JwtAccessDeniedHandler.class,
        CustomUserDetailsService.class,
        GlobalExceptionHandler.class,
        GlobalExceptionAndSecurityTest.TestController.class
})
@TestPropertySource(properties = {
        "app.jwt.secret=test-jwt-secret-key-for-accountbook-project-256bit-minimum",
        "app.jwt.access-token-expiration=3600000",
        "app.jwt.refresh-token-expiration=604800000"
})
class GlobalExceptionAndSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @MockitoBean
    private UserRepository userRepository;

    @RestController
    static class TestController {

        @GetMapping("/api/protected/me")
        public ApiResponse<String> protectedMe(@AuthenticationPrincipal CustomUserDetails userDetails) {
            return ApiResponse.ok(userDetails.getEmail());
        }

        @GetMapping("/api/auth/business-error")
        public ApiResponse<Void> businessError() {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }

        @PostMapping("/api/auth/validate")
        public ApiResponse<Void> validate(@Valid @RequestBody SampleRequest request) {
            return ApiResponse.ok();
        }

        @PostMapping("/api/auth/logout")
        public ApiResponse<Void> logout() {
            return ApiResponse.ok();
        }
    }

    record SampleRequest(@NotBlank(message = "이메일은 필수입니다.") String email) {
    }

    @Test
    @DisplayName("OpenAPI 문서에 Bearer 인증과 공개 API 접근 권한을 표시한다")
    void openApiDescribesBearerAuthentication() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.type").value("http"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.bearerFormat").value("JWT"))
                .andExpect(jsonPath("$.paths['/api/protected/me'].get.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/auth/logout'].post.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/auth/validate'].post.security").doesNotExist());
    }

    @Test
    @DisplayName("인증 없이 보호된 엔드포인트 접근 시 401과 공통 에러 응답을 반환한다")
    void unauthorizedAccessReturns401() throws Exception {
        mockMvc.perform(get("/api/protected/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("A001"));
    }

    @Test
    @DisplayName("유효하지 않은 토큰으로 접근 시 401(A003)을 반환한다")
    void invalidTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/protected/me")
                        .header("Authorization", "Bearer invalid.token.value"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("A003"));
    }

    @Test
    @DisplayName("만료된 토큰으로 접근 시 401(A004)을 반환한다")
    void expiredTokenReturns401() throws Exception {
        CustomUserDetailsService userDetailsService = new CustomUserDetailsService(userRepository);
        JwtTokenProvider expiredProvider = new JwtTokenProvider(
                "test-jwt-secret-key-for-accountbook-project-256bit-minimum",
                -1000L, -1000L, userDetailsService);
        String expiredToken = expiredProvider.createAccessToken(1L, "user@example.com");

        mockMvc.perform(get("/api/protected/me")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("A004"));
    }

    @Test
    @DisplayName("Refresh Token을 Access Token 자리에 사용하면 401(A003)을 반환한다")
    void refreshTokenRejectedAsAccessToken() throws Exception {
        String refreshToken = jwtTokenProvider.createRefreshToken(1L, "user@example.com");

        mockMvc.perform(get("/api/protected/me")
                        .header("Authorization", "Bearer " + refreshToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("A003"));
    }

    @Test
    @DisplayName("유효한 Access Token으로 보호된 엔드포인트 접근 시 200과 공통 성공 응답을 반환한다")
    void validAccessTokenSucceeds() throws Exception {
        User user = User.builder()
                .id(1L)
                .email("user@example.com")
                .password("encoded")
                .phoneNumber("010-1234-5678")
                .name("테스터")
                .build();
        given(userRepository.findByEmail("user@example.com")).willReturn(Optional.of(user));

        String accessToken = jwtTokenProvider.createAccessToken(1L, "user@example.com");

        mockMvc.perform(get("/api/protected/me")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data").value("user@example.com"));
    }

    @Test
    @DisplayName("BusinessException 발생 시 ErrorCode에 맞는 상태 코드와 응답을 반환한다")
    void businessExceptionHandled() throws Exception {
        mockMvc.perform(get("/api/auth/business-error"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("U002"));
    }

    @Test
    @DisplayName("유효성 검증 실패 시 400(C001)과 필드 에러 목록을 반환한다")
    void validationExceptionHandled() throws Exception {
        mockMvc.perform(post("/api/auth/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.code").value("C001"))
                .andExpect(jsonPath("$.data[0].field").value("email"));
    }
}
