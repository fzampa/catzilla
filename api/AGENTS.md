# api/ — Spring Boot service

Java 25, Spring Boot 4.2, Gradle (Kotlin DSL). Dependency and plugin versions live in `gradle/libs.versions.toml`, except Spring-managed starters, which have no version.

## Commands

Run from `api/`:

```bash
./gradlew build             # spotlessCheck + Error Prone + all tests + JaCoCo report
./gradlew spotlessApply     # format Java and Gradle files
./gradlew updateContract    # regenerate ../contracts/openapi.yaml after an API change
./gradlew bootTestRun       # run locally with PostgreSQL in Docker (Testcontainers)
./gradlew bootRun           # run against DATABASE_URL / DATABASE_USERNAME / DATABASE_PASSWORD
```

## Conventions

- **Package by feature, then by layer ([ADR-002](../docs/adr/ADR-002-repository-and-backend.md)):** `app.catzilla.api.<feature>` has `controller` (controllers, request and response bodies), `service` (business rules, settings, events), `model` (entities and their repositories) and `exception` packages, created only when needed. Make a class or method `public` only if another package uses it. Use a repository only from its own service, for example `UserRepository` only from `UserService`; everything else calls that service. Use another feature only through its services, never its `controller` or `model`. `user.model` is the exception: others may read a `User`, but change it only through `UserService`. A part of a feature with its own controller and service can be a sub-feature with the same packages, such as `auth.passwordreset`; it may use the rest of its feature, except its repositories, but not in cycles. Put cross-cutting code in `app.catzilla.api.shared`. `ArchitectureTest` checks these rules and forbids dependency cycles between features. Integration tests go in the feature's `service` package.
- **Tenancy ([ADR-003](../docs/adr/ADR-003-multi-tenancy-users-and-roles.md)):** Home data lives under `/v1/homes/{homeId}/...` and every such request passes the membership check (no access: 404; wrong role: 403). Take the user only from the authenticated principal. Every Home table has `home_id`, and every Home query filters by it. Use UUIDs for IDs. Test each Home endpoint with a user from another Home.
- **Authentication ([ADR-004](../docs/adr/ADR-004-authentication.md)):** Spring Security resource server with RS256 JWTs issued by this API via `JwtEncoder`; never hand-write JWT or password-hashing code. The user ID is the token's `sub`; tokens carry no Homes, roles or personal data. Passwords use the `DelegatingPasswordEncoder` (Argon2id). In controllers, get the user with `@AuthenticationPrincipal Jwt jwt` and `CurrentUser.id(jwt)`. New endpoints require authentication by default; only add public paths in `shared/security/SecurityConfiguration`. Registering doesn't sign in: sign-in needs a verified email. Integration tests get tokens by registering, setting `users.email_verified` in the database and calling `/v1/auth/login` (see `signedUp` in `AuthApiIntegrationTest`).
- **Events ([ADR-005](../docs/adr/ADR-005-application-events.md)):** work outside the database that must happen only after a commit (sending a link, a notification) is published as an event from the `@Transactional` service method and handled in a `@TransactionalEventListener`. Events are past-tense records carrying IDs and values, not entities. A failing listener only logs an error and doesn't fail the request, and the event is lost if the API stops before it runs. Call services directly for anything the request needs or that must be saved in the same transaction. Test that the listener runs after a successful request and not after a rollback.
- **HTTP:** everything is under the `/api` context path. Version public endpoints as `/v1/...` in controller mappings (`/api/v1/...` externally). Validate request bodies with Jakarta Validation.
- **Database:** schema changes only through new Flyway migrations in `src/main/resources/db/migration` (`V<n>__<description>.sql`). Never edit an applied migration. Hibernate runs with `ddl-auto: validate`.
- **Contract:** every change to the API surface needs `./gradlew updateContract` and the updated `contracts/openapi.yaml` in the same commit. `OpenApiContractTest` fails otherwise. Both start the full app, so they need Docker; without it the test is skipped locally but still runs in CI.
- **Tests:** unit tests need no Spring context where possible. Anything that touches the database uses Testcontainers PostgreSQL (`@Testcontainers(disabledWithoutDocker = true)`), never H2.
- **Static analysis:** Error Prone warnings fail the build for main code. Fix them rather than suppressing them; if a suppression is necessary, add `@SuppressWarnings("<Check>")` with a comment explaining why.
- **Configuration:** `application.yaml` reads secrets from environment variables, and from an optional, git-ignored `api/.env` (template: `.env.example`). Never commit real credentials.
- **CORS:** `shared/web/CorsFilterConfiguration` allows only the origins in `CORS_ALLOWED_ORIGINS` (empty by default). It exists for local development; the deployment is same-origin behind Caddy, so don't set it there or widen it to `*`.
