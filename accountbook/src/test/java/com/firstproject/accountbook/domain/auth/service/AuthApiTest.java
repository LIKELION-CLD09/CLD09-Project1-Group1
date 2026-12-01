/*
작성일: 2026-12-01
작성자: 최용건
설명: 저장소를 대체한 MVC 테스트로 회원가입, 로그인, 재발급과 로그아웃 API를 확인한다.
*/
package com.firstproject.accountbook.domain.auth.service;

import com.firstproject.accountbook.domain.account.entity.Account;
import com.firstproject.accountbook.domain.account.repository.AccountRepository;
import com.firstproject.accountbook.domain.auth.controller.AuthController;
import com.firstproject.accountbook.domain.user.entity.User;
import com.firstproject.accountbook.domain.user.repository.UserRepository;
import com.firstproject.accountbook.global.common.ApiResponse;
import com.firstproject.accountbook.global.config.SecurityConfig;
import com.firstproject.accountbook.global.exception.GlobalExceptionHandler;
import com.firstproject.accountbook.global.security.CustomUserDetails;
import com.firstproject.accountbook.global.security.CustomUserDetailsService;
import com.firstproject.accountbook.global.security.JwtAccessDeniedHandler;
import com.firstproject.accountbook.global.security.JwtAuthenticationEntryPoint;
import com.firstproject.accountbook.global.security.JwtTokenProvider;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import({AuthService.class, SignupWriter.class, SecurityConfig.class, JwtTokenProvider.class,
        JwtAuthenticationEntryPoint.class, JwtAccessDeniedHandler.class,
        CustomUserDetailsService.class, GlobalExceptionHandler.class, AuthApiTest.ProtectedController.class})
@TestPropertySource(properties = {
        "app.jwt.secret=test-jwt-secret-key-for-accountbook-project-256bit-minimum",
        "app.jwt.access-token-expiration=3600000",
        "app.jwt.refresh-token-expiration=604800000"
})
class AuthApiTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtTokenProvider jwtTokenProvider;
    @Autowired private CustomUserDetailsService userDetailsService;
    @MockitoBean private UserRepository userRepository;
    @MockitoBean private AccountRepository accountRepository;

    // 로그아웃 후에도 액세스 토큰으로 인증되는지 확인할 테스트용 API
    @RestController
    static class ProtectedController {
        @GetMapping("/api/protected/auth-test")
        ApiResponse<String> currentUser(@AuthenticationPrincipal CustomUserDetails user) {
            return ApiResponse.ok(user.getEmail());
        }
    }

    // 가입 성공 시 비밀번호 해시와 기본 계좌 생성 여부를 확인
    @Test
    void signupCreatesUserAndDefaultAccount() throws Exception {
        given(userRepository.save(any(User.class))).willAnswer(invocation -> {
            User submitted = invocation.getArgument(0);
            return User.builder().id(1L).email(submitted.getEmail()).password(submitted.getPassword())
                    .name(submitted.getName()).phoneNumber(submitted.getPhoneNumber()).build();
        });

        mockMvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
                        .content(signupJson("user@example.com", "password123", "010-1234-5678")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.userId").value(1));

        ArgumentCaptor<User> user = ArgumentCaptor.forClass(User.class);
        ArgumentCaptor<Account> account = ArgumentCaptor.forClass(Account.class);
        verify(userRepository).save(user.capture());
        verify(accountRepository).save(account.capture());
        assertThat(passwordEncoder.matches("password123", user.getValue().getPassword())).isTrue();
        assertThat(user.getValue().getPassword()).isNotEqualTo("password123");
        assertThat(user.getValue().getPhoneNumber()).isEqualTo("010-1234-5678");
        assertThat(account.getValue().getUser().getId()).isEqualTo(1L);
    }

    // 중복 이메일과 휴대폰 번호가 각각의 오류 코드로 거부되는지 확인
    @Test
    void signupRejectsDuplicateEmailAndPhone() throws Exception {
        given(userRepository.existsByEmail("user@example.com")).willReturn(true);
        mockMvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
                        .content(signupJson("user@example.com", "password123", "010-1234-5678")))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("U002"));
        given(userRepository.existsByPhoneNumber("010-1234-5678")).willReturn(true);
        mockMvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
                        .content(signupJson("other@example.com", "password123", "010-1234-5678")))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("U003"));
        verify(userRepository, never()).save(any(User.class));
        verify(accountRepository, never()).save(any(Account.class));
    }

    // 짧거나 바이트 제한을 초과한 비밀번호를 거부하고 응답에서 원문을 숨기는지 확인
    @Test
    void signupRejectsShortOrOverlongPasswordsWithoutEchoingThem() throws Exception {
        for (String password : new String[]{"short", "가".repeat(25), "😀".repeat(4)}) {
            String body = mockMvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
                            .content(signupJson("user@example.com", password, "010-1234-5678")))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("C001"))
                    .andReturn().getResponse().getContentAsString();
            assertThat(body).doesNotContain(password);
        }
        verify(userRepository, never()).save(any(User.class));
    }

    // UTF-8 기준 72바이트인 비밀번호가 허용되고 해시되는지 확인
    @Test
    void signupAcceptsPasswordAtBcryptByteLimit() throws Exception {
        given(userRepository.save(any(User.class))).willAnswer(invocation -> {
            User submitted = invocation.getArgument(0);
            return User.builder().id(1L).password(submitted.getPassword()).build();
        });
        mockMvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
                        .content(signupJson("user@example.com", "가".repeat(24), "010-1234-5678")))
                .andExpect(status().isCreated());
        ArgumentCaptor<User> user = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(user.capture());
        assertThat(passwordEncoder.matches("가".repeat(24), user.getValue().getPassword())).isTrue();
    }

    // 잘못된 이메일과 누락된 필수 정보가 가입 요청에서 거부되는지 확인
    @Test
    void signupRejectsInvalidUserFields() throws Exception {
        mockMvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"not-an-email\",\"password\":\"password123\","
                                + "\"name\":\"\",\"phoneNumber\":\"\"}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("C001"));
        verify(userRepository, never()).save(any(User.class));
    }

    // 전화번호 형식이 아닌 입력은 가입을 거부
    @Test
    void signupRejectsInvalidPhoneNumbers() throws Exception {
        for (String phone : new String[]{
                "string", "010-123-4567", "010-12345-6789", "011-1234-5678",
                "01012345678", "010-1234-567a", "010-１２３４-５６７８", " 010-1234-5678"}) {
            mockMvc.perform(post("/api/auth/signup").contentType(MediaType.APPLICATION_JSON)
                            .content(signupJson("user@example.com", "password123", phone)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("C001"))
                    .andExpect(jsonPath("$.data[0].field").value("phoneNumber"));
        }
        verify(userRepository, never()).save(any(User.class));
        verify(accountRepository, never()).save(any(Account.class));
    }

    // 로그인 시 토큰 종류와 회원 ID 및 저장된 리프레시 토큰을 확인
    @Test
    void loginIssuesTokensAndStoresRefreshToken() throws Exception {
        User user = User.builder().id(1L).email("user@example.com")
                .password(passwordEncoder.encode("password123")).name("Tester")
                .phoneNumber("010-1234-5678").build();
        given(userRepository.findByEmail(user.getEmail())).willReturn(Optional.of(user));
        given(userRepository.findByIdForUpdate(1L)).willReturn(Optional.of(user));

        MvcResult result = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"user@example.com\",\"password\":\"password123\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true))
                .andReturn();
        String body = result.getResponse().getContentAsString();
        String access = JsonPath.read(body, "$.data.accessToken");
        String refresh = JsonPath.read(body, "$.data.refreshToken");
        assertThat(jwtTokenProvider.isAccessToken(access)).isTrue();
        assertThat(jwtTokenProvider.isRefreshToken(refresh)).isTrue();
        assertThat(jwtTokenProvider.getUserId(access)).isEqualTo(1L);
        assertThat(user.getRefreshToken()).isEqualTo(refresh);
    }

    // 없는 이메일과 잘못된 비밀번호에 동일한 로그인 실패 응답을 반환하는지 확인
    @Test
    void loginRejectsUnknownEmailAndIncorrectPasswordWithSameError() throws Exception {
        User user = User.builder().id(1L).email("user@example.com")
                .password(passwordEncoder.encode("password123")).build();
        given(userRepository.findByEmail("user@example.com")).willReturn(Optional.of(user));
        for (String email : new String[]{"user@example.com", "missing@example.com"}) {
            mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"" + email + "\",\"password\":\"incorrect\"}"))
                    .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("A006"));
        }
        assertThat(user.getRefreshToken()).isNull();
    }

    // 토큰 교체, 이전 토큰 재사용 거부와 로그아웃 후 액세스 토큰 유효 여부 확인
    @Test
    void refreshRotatesTokenAndLogoutPreventsReuse() throws Exception {
        User user = User.builder().id(1L).email("user@example.com").build();
        String oldToken = jwtTokenProvider.createRefreshToken(1L, user.getEmail());
        user.updateRefreshToken(oldToken);
        given(userRepository.findByIdForUpdate(1L)).willReturn(Optional.of(user));
        given(userRepository.findByEmail(user.getEmail())).willReturn(Optional.of(user));

        MvcResult result = mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                        .content(tokenJson(oldToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true)).andReturn();
        String newToken = JsonPath.read(result.getResponse().getContentAsString(), "$.data.refreshToken");
        String access = JsonPath.read(result.getResponse().getContentAsString(), "$.data.accessToken");
        assertThat(newToken).isNotEqualTo(oldToken).isEqualTo(user.getRefreshToken());
        assertThat(jwtTokenProvider.isAccessToken(access)).isTrue();
        assertThat(jwtTokenProvider.isRefreshToken(newToken)).isTrue();

        for (String endpoint : new String[]{"/api/auth/refresh", "/api/auth/logout"}) {
            mockMvc.perform(post(endpoint).header("Authorization", "Bearer " + access)
                            .contentType(MediaType.APPLICATION_JSON).content(tokenJson(oldToken)))
                    .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("A005"));
        }
        assertThat(user.getRefreshToken()).isEqualTo(newToken);
        mockMvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON).content(tokenJson(newToken)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
        assertThat(user.getRefreshToken()).isNull();
        mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON).content(tokenJson(newToken)))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("A005"));
        mockMvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON).content(tokenJson(newToken)))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("A005"));
        mockMvc.perform(get("/api/protected/auth-test").header("Authorization", "Bearer " + access))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data").value(user.getEmail()));
    }

    // 재로그인 시 이전 리프레시 토큰만 교체되는지 확인
    @Test
    void secondLoginInvalidatesOnlyPreviousRefreshToken() throws Exception {
        User user = User.builder().id(1L).email("user@example.com")
                .password(passwordEncoder.encode("password123")).build();
        given(userRepository.findByEmail(user.getEmail())).willReturn(Optional.of(user));
        given(userRepository.findByIdForUpdate(1L)).willReturn(Optional.of(user));
        String loginJson = "{\"email\":\"user@example.com\",\"password\":\"password123\"}";
        String firstBody = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String secondBody = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String firstRefresh = JsonPath.read(firstBody, "$.data.refreshToken");
        String secondRefresh = JsonPath.read(secondBody, "$.data.refreshToken");
        String firstAccess = JsonPath.read(firstBody, "$.data.accessToken");
        assertThat(firstRefresh).isNotEqualTo(secondRefresh);
        mockMvc.perform(post("/api/auth/refresh").contentType(MediaType.APPLICATION_JSON).content(tokenJson(firstRefresh)))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("A005"));
        mockMvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + firstAccess)
                        .contentType(MediaType.APPLICATION_JSON).content(tokenJson(firstRefresh)))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("A005"));
        assertThat(user.getRefreshToken()).isEqualTo(secondRefresh);
        mockMvc.perform(get("/api/protected/auth-test").header("Authorization", "Bearer " + firstAccess))
                .andExpect(status().isOk());
    }

    // 위조, 만료, 잘못된 종류와 누락된 토큰이 거부되는지 확인
    @Test
    void refreshAndLogoutRejectInvalidTokens() throws Exception {
        User user = User.builder().id(1L).email("user@example.com").build();
        given(userRepository.findByEmail(user.getEmail())).willReturn(Optional.of(user));
        String access = jwtTokenProvider.createAccessToken(1L, user.getEmail());
        JwtTokenProvider expiredProvider = new JwtTokenProvider(
                "test-jwt-secret-key-for-accountbook-project-256bit-minimum",
                3600000, -10000, userDetailsService);
        JwtTokenProvider otherSigner = new JwtTokenProvider(
                "another-jwt-secret-key-for-accountbook-project-256bit-minimum",
                3600000, 604800000, userDetailsService);
        String[] invalidTokens = {
                "invalid.jwt.token",
                otherSigner.createRefreshToken(1L, "user@example.com"),
                expiredProvider.createRefreshToken(1L, "user@example.com"),
                jwtTokenProvider.createAccessToken(1L, "user@example.com"),
                jwtTokenProvider.createRefreshToken(2L, "missing@example.com")
        };
        for (String endpoint : new String[]{"/api/auth/refresh", "/api/auth/logout"}) {
            for (String token : invalidTokens) {
                mockMvc.perform(post(endpoint).header("Authorization", "Bearer " + access)
                                .contentType(MediaType.APPLICATION_JSON).content(tokenJson(token)))
                        .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("A005"));
            }
            mockMvc.perform(post(endpoint).header("Authorization", "Bearer " + access)
                            .contentType(MediaType.APPLICATION_JSON).content("{}"))
                    .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("C001"));
        }
    }

    // 로그아웃은 유효한 액세스 토큰 헤더가 필수
    @Test
    void logoutRequiresValidAccessToken() throws Exception {
        JwtTokenProvider expiredProvider = new JwtTokenProvider(
                "test-jwt-secret-key-for-accountbook-project-256bit-minimum",
                -10000, 604800000, userDetailsService);
        String refresh = jwtTokenProvider.createRefreshToken(1L, "user@example.com");
        mockMvc.perform(post("/api/auth/logout").contentType(MediaType.APPLICATION_JSON).content(tokenJson(refresh)))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("A001"));
        for (String token : new String[]{"invalid.jwt.token", refresh}) {
            mockMvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON).content(tokenJson(refresh)))
                    .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("A003"));
        }
        String expiredAccess = expiredProvider.createAccessToken(1L, "user@example.com");
        mockMvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + expiredAccess)
                        .contentType(MediaType.APPLICATION_JSON).content(tokenJson(refresh)))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("A004"));
        verify(userRepository, never()).findByIdForUpdate(any());
    }

    // 다른 회원의 리프레시 토큰으로 로그아웃할 수 없음
    @Test
    void logoutRejectsAnotherUsersRefreshToken() throws Exception {
        User authenticated = User.builder().id(1L).email("one@example.com").build();
        User other = User.builder().id(2L).email("two@example.com").build();
        String access = jwtTokenProvider.createAccessToken(authenticated.getId(), authenticated.getEmail());
        String refresh = jwtTokenProvider.createRefreshToken(other.getId(), other.getEmail());
        other.updateRefreshToken(refresh);
        given(userRepository.findByEmail(authenticated.getEmail())).willReturn(Optional.of(authenticated));
        given(userRepository.findByIdForUpdate(other.getId())).willReturn(Optional.of(other));

        mockMvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + access)
                        .contentType(MediaType.APPLICATION_JSON).content(tokenJson(refresh)))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.code").value("A005"));
        assertThat(other.getRefreshToken()).isEqualTo(refresh);
    }

    // 테스트용 리프레시 토큰 요청 본문 생성
    private String tokenJson(String token) {
        return "{\"refreshToken\":\"" + token + "\"}";
    }

    // 테스트용 회원가입 요청 본문 생성
    private String signupJson(String email, String password, String phoneNumber) {
        return "{\"email\":\"" + email + "\",\"password\":\"" + password
                + "\",\"name\":\"Tester\",\"phoneNumber\":\"" + phoneNumber + "\"}";
    }
}
