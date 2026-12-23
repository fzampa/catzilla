# catzilla-api

The Catzilla backend: users, Homes and their members, cats, feeding schedules and logs (see the [product vision](../docs/product-vision.md)).

Spring Boot 4.2 service on Java 25, with PostgreSQL and Flyway. Every endpoint is served under `/api`.

## Run

```bash
./gradlew bootTestRun   # starts PostgreSQL in Docker automatically (needs Docker)
```

Health check: <http://localhost:8080/api/actuator/health>. OpenAPI: <http://localhost:8080/api/v3/api-docs>.

To use an existing database instead, set `DATABASE_URL`, `DATABASE_USERNAME` and `DATABASE_PASSWORD` and run `./gradlew bootRun`.

## Authentication

Email and password sign-in with JWT access tokens and rotating refresh tokens ([ADR-004](../docs/adr/ADR-004-authentication.md)).

| Endpoint | Auth | Purpose |
|---|---|---|
| `POST /api/v1/auth/register` | public | Create an account (`email`, `password` of 10–128 characters, `displayName`) and send an email verification link. 201 with no body: it doesn't sign in. 409 if the email exists |
| `POST /api/v1/auth/login` | public | Sign in. 401 "Invalid email or password."; 403 when the password is right but the email isn't verified yet; 429 with `Retry-After` after 5 failures per email or 20 per IP in 15 minutes |
| `POST /api/v1/auth/refresh` | refresh token | New access and refresh token; the old refresh token can't be reused (reuse signs the user out everywhere) |
| `POST /api/v1/auth/logout` | refresh token | Ends that session; always 204 |
| `GET /api/v1/me` | access token | The signed-in user's profile |
| `POST /api/v1/auth/verify-email` | public | Confirms the `token` from an email verification link. 204, also when the link was already used; 400 if invalid or expired |
| `POST /api/v1/auth/forgot-password` | public | Sends a password reset link to `email`. Always 204, also when the email has no account; 429 with `Retry-After` after 3 requests per email or 20 per IP in 15 minutes |
| `POST /api/v1/auth/reset-password` | public | Sets a new `password` with the `token` from a reset link, verifies the email and ends all sessions. It doesn't sign in. 204; 400 if the link is invalid, expired, replaced or already used |

- Send the access token as `Authorization: Bearer <accessToken>`. It lasts 15 minutes; refresh tokens last 30 days.
- `login` accepts `"tokenDelivery": "COOKIE"` (web app): the refresh token is then set as an `HttpOnly` cookie limited to `/api/v1/auth` instead of being returned in the body. `refresh` and `logout` read it from the body (`refreshToken`) or that cookie.
- Errors are [problem details](https://www.rfc-editor.org/rfc/rfc9457) (`application/problem+json`).
- Without `JWT_PRIVATE_KEY` the API signs with a temporary key and logs a warning; see `.env.example`.
- Sign-up creates an email verification link to `<APP_BASE_URL>/verify-email?token=…`, valid for 24 hours. **For now the link is written to the API log** (`LoggingVerificationLinkSender`) instead of being emailed; copy it from the console.
- Password reset links go to `<APP_BASE_URL>/reset-password?token=…`, work once within 1 hour, and are **also written to the API log** (`LoggingPasswordResetLinkSender`). A new link replaces the earlier one.

## Checks

```bash
./gradlew build           # format check, Error Prone, tests, coverage (build/reports/jacoco)
./gradlew spotlessApply   # fix formatting
./gradlew updateContract  # regenerate ../contracts/openapi.yaml after API changes
```

See [AGENTS.md](AGENTS.md) for conventions.
