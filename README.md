# CLD09-Project1-Group1
花계부 (자산 관리 시스템 MVP)

## 인증 API

모든 응답은 `success`, `code`, `message`, `data`(있는 경우), `timestamp` 형식을 사용합니다.

### 회원가입

`POST /api/auth/signup`

```json
{
  "email": "user@example.com",
  "password": "password123",
  "name": "사용자",
  "phoneNumber": "010-1234-5678"
}
```

이메일과 휴대폰 번호는 중복될 수 없습니다. 비밀번호는 8자 이상이며 UTF-8 기준 72바이트 이하여야 합니다. 가입 성공 시 회원과 기본 계좌를 함께 생성하고 `201 Created`와 `data.userId`를 반환합니다. 입력 오류는 `400` (`C001`), 이메일 또는 휴대폰 번호 중복은 `409` (`U002`, `U003`)입니다.

### 로그인

`POST /api/auth/login`

```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

성공 시 `200 OK`와 `data.accessToken`, `data.refreshToken`을 반환하고 리프레시 토큰을 회원 정보에 저장합니다. 인증 실패는 `401` (`A006`)입니다. 한 회원은 하나의 로그인 세션을 사용하므로 새 로그인 시 이전 토큰은 무효화됩니다. 보호된 API 호출에는 `Authorization: Bearer <accessToken>` 헤더를 사용합니다. 토큰 재발급 API는 아직 구현되지 않았습니다.
