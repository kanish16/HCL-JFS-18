# API and Postman testing

Start MySQL, configure the environment as described in [README.md](README.md), then start the app. Base URL: `http://localhost:8080`. Import `postman/JWT Security Assignment.postman_collection.json`. Its collection variables are `baseUrl`, `adminToken`, and `studentToken`.

## Accounts and requests

### Register a student (optional)

`POST /api/auth/register`, no token required:

```json
{
  "username": "student1",
  "password": "StudentPass123!"
}
```

Expected: **201 Created**

```json
{"message":"Student registered successfully"}
```

The endpoint always assigns `STUDENT`; there is deliberately no public role field. Duplicate username returns 409. Invalid request data returns 400.

### Login

`POST /api/auth/login`, no token required:

```json
{
  "username": "admin",
  "password": "ChangeThisTestAdminPass123!"
}
```

Expected: **200 OK**. Save `accessToken` as the `adminToken` variable:

```json
{
  "accessToken": "<signed-JWT>",
  "tokenType": "Bearer",
  "expiresInSeconds": 900
}
```

Log in with `student1` / `StudentPass123!` to obtain `studentToken`. Copy each returned JWT into Postman's collection variable, or send it directly in `Authorization: Bearer <token>`. Login with an incorrect username/password returns **401 Unauthorized**.

### Public health

`GET /api/auth/health`, no token:

```json
{"status":"ok"}
```

Expected: **200 OK**.

### Protected resources

| Request | Expected result |
|---|---|
| `GET /api/student/profile` without token | 401 Unauthorized |
| `GET /api/student/profile` as STUDENT | 200 OK |
| `GET /api/student/profile` as ADMIN | 200 OK |
| `GET /api/student/dashboard` as STUDENT | 200 OK |
| `GET /api/student/dashboard` as ADMIN | 403 Forbidden; dashboard is STUDENT-only |
| `GET /api/admin/dashboard` as STUDENT | 403 Forbidden |
| `GET /api/admin/dashboard` as ADMIN | 200 OK |
| Any protected request with malformed/wrong-signature JWT | 401 Unauthorized |
| Any protected request with expired JWT | 401 Unauthorized |

Examples of successful response bodies:

```json
{"username":"student1","role":"ROLE_STUDENT","message":"Student profile"}
```

```json
{"message":"Admin dashboard","username":"admin"}
```

The student dashboard returns `{"message":"Student dashboard","username":"student1"}`. Unauthorized responses use `{"error":"Unauthorized"}`; forbidden responses use `{"error":"Forbidden"}`.

To test an expired token, set `JWT_EXPIRATION_MS=1000`, restart the app, log in, wait at least two seconds, then make a protected request with that token. For the standard 15-minute setting, wait until the response's `expiresInSeconds` has passed. To test signature failure, change one character in the token and send it as a bearer token. Do not place tokens in URLs or share them.

## Assignment test-case matrix

| Test Case | Expected Result |
|---|---|
| Login with valid ADMIN credentials | 200 OK + JWT |
| Login with valid STUDENT credentials | 200 OK + JWT |
| Login with incorrect password | 401 Unauthorized |
| Access public endpoint without token (`GET /api/auth/health`) | 200 OK |
| Access protected endpoint without token | 401 Unauthorized |
| STUDENT accessing student endpoint (`/api/student/profile` or `/dashboard`) | 200 OK |
| STUDENT accessing admin endpoint | 403 Forbidden |
| ADMIN accessing admin endpoint | 200 OK |
| ADMIN accessing shared student profile endpoint | 200 OK |
| Access endpoint with invalid JWT | 401 Unauthorized |
| Access endpoint with expired JWT | 401 Unauthorized |

The profile endpoint is intentionally shared between the two roles. The student dashboard follows its more specific requirement and is STUDENT-only.
