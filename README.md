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

이메일과 휴대폰 번호는 중복될 수 없습니다. 휴대폰 번호는 하이픈을 포함한 `010-1234-5678` 형식이어야 합니다. 비밀번호는 8자 이상이며 UTF-8 기준 72바이트 이하여야 합니다. 가입 성공 시 회원과 기본 계좌를 함께 생성하고 `201 Created`와 `data.userId`를 반환합니다. 입력 오류는 `400` (`C001`), 이메일 또는 휴대폰 번호 중복은 `409` (`U002`, `U003`)입니다.

### 로그인

`POST /api/auth/login`

```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

성공 시 `200 OK`와 `data.accessToken`, `data.refreshToken`을 반환하고 리프레시 토큰을 회원 정보에 저장합니다. 인증 실패는 `401` (`A006`)입니다. 회원당 리프레시 토큰은 하나이므로 새 로그인 시 이전 토큰으로는 재발급할 수 없습니다. 기존 액세스 토큰은 만료까지 유효합니다. 보호된 API 호출에는 `Authorization: Bearer <accessToken>` 헤더를 사용합니다.

### 토큰 재발급

`POST /api/auth/refresh`

```json
{"refreshToken": "<현재 리프레시 토큰>"}
```

유효하고 저장된 토큰과 일치하면 `200 OK`와 새 `data.accessToken`, `data.refreshToken`을 반환합니다. 클라이언트는 두 토큰을 모두 교체해야 하며 이전 리프레시 토큰은 재사용할 수 없습니다. 만료, 위조, 종류 오류, 로그아웃 또는 교체된 토큰은 `401` (`A005`), 누락된 토큰은 `400` (`C001`)입니다.

### 로그아웃

`POST /api/auth/logout`

```json
{"refreshToken": "<현재 리프레시 토큰>"}
```

현재 리프레시 토큰을 검증하고 삭제한 뒤 `200 OK`를 반환합니다. 잘못되거나 이미 사용된 토큰은 `401` (`A005`), 누락된 토큰은 `400` (`C001`)입니다. 클라이언트도 보유한 토큰을 삭제해야 합니다. 이미 발급된 액세스 토큰은 즉시 무효화되지 않고 만료까지 유효합니다.
