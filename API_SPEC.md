# Hi-Teens API 명세서

**Base URL** `http://localhost:8080`  
**인증 방식** Bearer Token (JWT)  
**Content-Type** `application/json`

---

## 목차

1. [공통 규칙](#1-공통-규칙)
2. [이메일 인증 API](#2-이메일-인증-api)
3. [인증 API (회원가입 / 로그인)](#3-인증-api)
4. [고민 API](#4-고민-api)
5. [채팅 API (HTTP)](#5-채팅-api-http)
6. [채팅 API (WebSocket)](#6-채팅-api-websocket)

---

## 1. 공통 규칙

### 역할(Role)

| 값 | 설명 |
|----|------|
| `USER` | 일반 사용자 (청소년) |
| `COUNSELOR` | 상담사 (고등학생 / 대학생) |

> COUNSELOR 가입 시 이메일 도메인은 반드시 `hs.kr` 또는 `ac.kr` 이어야 합니다.

### 인증 헤더

인증이 필요한 API는 모든 요청에 아래 헤더를 포함해야 합니다.

```
Authorization: Bearer {JWT_TOKEN}
```

### 공통 에러 응답

```json
{ "error": "에러 메시지" }
```

| HTTP 상태 | 의미 |
|-----------|------|
| `400` | 요청 값 오류 (유효성 검사 실패, 비즈니스 규칙 위반) |
| `403` | 권한 없음 (인증 안 됨, 역할 불일치) |
| `404` | 리소스 없음 |
| `500` | 서버 내부 오류 |

### 회원가입 전체 플로우

```
1. POST /api/email/send-verification  →  인증 코드 이메일 전송
2. POST /api/email/verify             →  인증 코드 확인
3. POST /api/auth/signup              →  회원가입 (인증 코드 포함)
```

---

## 2. 이메일 인증 API

### 2-1. 인증 코드 전송

```
POST /api/email/send-verification
```

인증 코드(6자리 숫자)를 이메일로 전송합니다. 코드는 **10분** 동안 유효합니다.

**Request Body**

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| `email` | String | Y | 수신 이메일 주소 |
| `role` | Role | Y | `USER` 또는 `COUNSELOR` |

```json
{
  "email": "user@example.com",
  "role": "USER"
}
```

**Response `200`**

```json
{ "message": "인증 코드가 이메일로 전송되었습니다." }
```

**에러 케이스**

| 상태 | 조건 |
|------|------|
| `400` | 이메일 형식 오류, COUNSELOR인데 허용되지 않는 도메인 |
| `500` | 이메일 서버 오류 |

---

### 2-2. 인증 코드 재전송

```
POST /api/email/resend-verification
```

기존 코드가 아직 유효하면 동일 코드를, 만료되었으면 새 코드를 재전송합니다.

**Request Body** — 2-1과 동일

**Response `200`**

```json
{ "message": "인증 코드가 재전송되었습니다." }
```

---

### 2-3. 인증 코드 확인

```
POST /api/email/verify
```

입력한 코드가 올바르면 해당 이메일을 **인증 완료** 상태로 표시합니다. 인증 완료 상태는 **30분** 동안 유지됩니다.

**Request Body**

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| `email` | String | Y | 인증할 이메일 주소 |
| `verificationCode` | String | Y | 수신한 6자리 인증 코드 |

```json
{
  "email": "user@example.com",
  "verificationCode": "123456"
}
```

**Response `200`**

```json
{ "message": "이메일 인증이 완료되었습니다." }
```

**에러 케이스**

| 상태 | 조건 |
|------|------|
| `400` | 코드 불일치 또는 만료 |

---

## 3. 인증 API

### 3-1. 회원가입

```
POST /api/auth/signup
```

이메일 인증이 완료된 상태에서만 가입이 가능합니다 (`POST /api/email/verify` 선행 필요).

**Request Body**

| 필드 | 타입 | 필수 | 제약 |
|------|------|------|------|
| `name` | String | Y | |
| `email` | String | Y | 이메일 형식 |
| `password` | String | Y | 최소 8자 |
| `role` | Role | Y | `USER` 또는 `COUNSELOR` |
| `verificationCode` | String | Y | 발급받은 인증 코드 |

```json
{
  "name": "홍길동",
  "email": "user@example.com",
  "password": "password123",
  "role": "USER",
  "verificationCode": "123456"
}
```

**Response `201`**

```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "email": "user@example.com",
  "name": "홍길동",
  "role": "USER"
}
```

**에러 케이스**

| 상태 | 조건 |
|------|------|
| `400` | 이미 가입된 이메일, 이메일 인증 미완료, 유효성 검사 실패 |

---

### 3-2. 로그인

```
POST /api/auth/login
```

**Request Body**

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| `email` | String | Y | 가입한 이메일 |
| `password` | String | Y | 비밀번호 |

```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response `200`**

```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "email": "user@example.com",
  "name": "홍길동",
  "role": "USER"
}
```

**에러 케이스**

| 상태 | 조건 |
|------|------|
| `400` | 이메일/비밀번호 불일치, 이메일 미인증 계정 |

---

## 4. 고민 API

> 모든 엔드포인트에 `Authorization: Bearer {token}` 헤더 필요

### 4-1. 고민 등록

```
POST /api/concerns
```

대기 큐에 고민을 등록합니다. **USER 역할만** 호출 가능합니다.

**Request Body**

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| `title` | String | Y | 고민 제목 |
| `content` | String | Y | 고민 내용 |

```json
{
  "title": "친구 관계 문제",
  "content": "친구와 다툰 후 화해하는 방법을 모르겠어요."
}
```

**Response `201`**

```json
{
  "registrationId": 1,
  "userId": 1,
  "title": "친구 관계 문제",
  "content": "친구와 다툰 후 화해하는 방법을 모르겠어요.",
  "createdAt": "2026-05-13T15:50:27.747088"
}
```

**에러 케이스**

| 상태 | 조건 |
|------|------|
| `403` | COUNSELOR 역할로 요청 |

---

### 4-2. 고민 수신

```
POST /api/concerns/receive
```

대기 중인 고민 하나를 가져와 채팅방을 생성합니다. **COUNSELOR 역할만** 호출 가능합니다.

**Request Body** — 없음

**Response `200`**

```json
{
  "roomId": 1,
  "concernId": 1,
  "title": "친구 관계 문제",
  "content": "친구와 다툰 후 화해하는 방법을 모르겠어요.",
  "userId": 1,
  "userName": "홍길동"
}
```

**에러 케이스**

| 상태 | 조건 |
|------|------|
| `403` | USER 역할로 요청 |
| `404` | 대기 중인 고민이 없음 |

---

## 5. 채팅 API (HTTP)

> 모든 엔드포인트에 `Authorization: Bearer {token}` 헤더 필요

### 5-1. 채팅방 목록 조회

```
GET /api/chat/rooms
```

현재 로그인한 사용자가 참여 중인 채팅방 목록을 반환합니다.

**Response `200`**

```json
[
  {
    "roomId": 1,
    "concernId": 1,
    "concernTitle": "친구 관계 문제",
    "userId": 1,
    "userName": "홍길동",
    "counselorId": 2,
    "counselorName": "김상담",
    "createdAt": "2026-05-13T15:50:47.436473"
  }
]
```

---

### 5-2. 채팅 메시지 목록 조회

```
GET /api/chat/{roomId}/messages
```

특정 채팅방의 전체 메시지를 반환합니다. 해당 채팅방의 참여자만 조회 가능합니다.

**Path Parameter**

| 파라미터 | 타입 | 설명 |
|----------|------|------|
| `roomId` | Long | 채팅방 ID |

**Response `200`**

```json
[
  {
    "messageId": 1,
    "roomId": 1,
    "senderId": 1,
    "senderName": "홍길동",
    "content": "안녕하세요.",
    "createdAt": "2026-05-13T15:51:10.123456"
  }
]
```

**에러 케이스**

| 상태 | 조건 |
|------|------|
| `403` | 채팅방 참여자가 아님 |
| `404` | 채팅방 없음 |

---

## 6. 채팅 API (WebSocket)

STOMP 프로토콜을 사용합니다.

### 연결

```
ws://localhost:8080/ws
```

SockJS를 통해 연결합니다. 연결 시 JWT 토큰을 STOMP CONNECT 헤더에 포함해야 합니다.

```
CONNECT
Authorization: Bearer {JWT_TOKEN}
```

### 6-1. 메시지 전송

**Publish Destination**

```
/app/chat.{roomId}
```

**Payload**

```json
{ "content": "안녕하세요!" }
```

### 6-2. 메시지 수신 (구독)

**Subscribe Destination**

```
/topic/room.{roomId}
```

**수신 메시지**

```json
{
  "messageId": 2,
  "roomId": 1,
  "senderId": 1,
  "senderName": "홍길동",
  "content": "안녕하세요!",
  "createdAt": "2026-05-13T15:55:00.000000"
}
```

### JavaScript 예시

```javascript
const socket = new SockJS('http://localhost:8080/ws');
const client = Stomp.over(socket);

client.connect(
  { Authorization: `Bearer ${token}` },
  () => {
    // 채팅방 구독
    client.subscribe('/topic/room.1', (message) => {
      console.log(JSON.parse(message.body));
    });

    // 메시지 전송
    client.send('/app/chat.1', {}, JSON.stringify({ content: '안녕하세요!' }));
  }
);
```
