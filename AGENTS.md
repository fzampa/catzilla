# Catzilla — agent guidance

Catzilla helps people look after their cats together: health, habits, weight and feeding schedules, shared within a **Home** by its members and, later, a temporary cat sitter. Read [docs/product-vision.md](docs/product-vision.md) for the concepts, the releases and the open questions before designing features.

This is a monorepo with a mobile/web app and its API. See [ADR-002](docs/adr/ADR-002-repository-and-backend.md) for the repository layout and backend decisions.

| Folder | What it is | Guide |
|---|---|---|
| `mobile/` | Expo + React Native + TypeScript app ([ADR-001](docs/adr/ADR-001-platform-framework.md)) | [mobile/AGENTS.md](mobile/AGENTS.md) |
| `api/` | Spring Boot (Java) API, served under `/api` | [api/AGENTS.md](api/AGENTS.md) |
| `contracts/` | `openapi.yaml`, generated from `api/` and committed | — |
| `site/` | Public landing page for `catzilla.app`, plain HTML and CSS ([ADR-006](docs/adr/ADR-006-public-landing-page.md)) | [site/README.md](site/README.md) |
| `infra/` | Home-network deployment (Docker Compose + Caddy) | [infra/README.md](infra/README.md) |
| `docs/` | Product vision (`product-vision.md`) and architecture decision records (`adr/`) | — |

Read the guide for the folder you are changing before you edit it.

## Project direction

- The initial release is a phone-oriented mini-MVP opened in a browser over the home network. The intended evolution is an iOS and Android mobile app.
- The public landing page in `site/` collects early-access interest ([ADR-006](docs/adr/ADR-006-public-landing-page.md)). It is one static page, separate from the app. The app itself is not a public, search-indexed website; do not add SEO or more public-site infrastructure without a product reason.
- **The Home is the tenant boundary.** All cat data belongs to one Home. Everyone is a user; "home member" and "cat sitter" (time-limited) are roles a user has per Home, one role per Home. A user can be a member of several Homes and a sitter for others at the same time. Model this as a user–Home membership with a role, not as user types. Scope every query and every authorization check to the Home; never return data just because the user is logged in. Follow [ADR-003](docs/adr/ADR-003-multi-tenancy-users-and-roles.md): the Home ID goes in the path (`/api/v1/homes/{homeId}/...`), the user comes only from the authenticated identity (never a client-supplied ID), and every Home request goes through the membership check.

- **Sign-in** is email and password with JWTs issued by this API. Follow [ADR-004](docs/adr/ADR-004-authentication.md) for tokens, where the app stores them, and the plan for Google and Apple sign-in.
- **The app and the landing page share one visual style.** New and changed screens in `mobile/` follow the look of `site/`: same palette, typeface, logo and component shapes. The rules are under [Visual style](mobile/AGENTS.md#visual-style). When the style changes in one of them, change the other in the same PR.

## Current state

Last updated: 2026-12-23. Check the code when this section and the code disagree, and correct this section.

**Built**

- API: register, sign in, refresh and sign out, `GET /v1/me`, and email verification links and password reset links. Both links are written to the API log instead of emailed.
- App: welcome, create account and sign-in screens, a "check your email" step, and a placeholder signed-in page, in the landing page's visual style with the Catzilla icon and splash screen.
- Landing page in `site/`, served at `catzilla.app` and `www.catzilla.app`. It should stay behind a Cloudflare Access login until the imprint and privacy policy are finished. Its email form says sign-ups aren't open, because nothing stores the addresses.
- Home-network deployment files in `infra/`. The first deployment hasn't happened yet.

**Next, in order**

1. Finish email verification: an endpoint to request a new link (rate-limited, cancels older links), then the app's `/verify-email` page, then a real email sender.
2. Internationalization of the app and API: Portuguese, English and German.
3. Homes with members and roles. These are the first protected screens, so the app also needs to refresh an expired access token and retry once.
4. Invite people to a Home by link.
5. Cats and their profiles, including allergies.
6. Feeding schedules.
7. Feeding logs, which complete the first version.
8. Landing page: service address and contact email to finish the imprint and privacy policy, then email sign-ups, then open `catzilla.app` to the public ([steps](docs/landing-page.md#remaining-steps)).

Later ideas: lost and found, cat sitter visit reports, cat colour themes. Questions to settle before building a feature are in the [product vision](docs/product-vision.md#open-questions).

**Known gaps**

- A new account whose verification link expired or was lost can't request another one yet. Resetting the password works around it, because a reset link also verifies the email.
- The app has no pages for resetting a password yet, so the `/reset-password` link in the API log doesn't open anything. Send its token to `POST /v1/auth/reset-password` instead.
- The app has only been tried on the web, never on iOS or Android.
- A signed-in user can't change their email or password.

## Working principles

- Before changing files, inspect the existing project structure and follow its established conventions.
- Prefer small, focused changes. Keep the app running on web and native platforms.
- Keep each project's toolchain inside its folder. Do not add a root `package.json`, JS workspaces or a root build tool without an ADR.
- An API change and its `contracts/openapi.yaml` update go in the same change. Regenerate the spec with `./gradlew updateContract` from `api/`; never edit it by hand.
- Keep business rules and data access independent of UI where practical; avoid adding abstraction without a concrete reuse need.
- In the API, side effects that must wait for a database commit (emails, notifications) go through application events and `@TransactionalEventListener`, following [ADR-005](docs/adr/ADR-005-application-events.md). Don't use events for the main flow of a request.
- Preserve types. Avoid `any` in TypeScript unless an external boundary makes it necessary and the reason is documented.
- Do not add credentials, secrets, or private home-network details (IPs, host names) to source control. Use the `.env.example` files as templates.
- For architectural decisions that affect future work, add a numbered ADR under `docs/adr/` and link it from this file.
- When a feature is finished, update "Current state" in the same PR: move the feature to "Built", remove gaps it closes and add new ones. Record smaller choices under "Smaller decisions". Keep this file under 200 lines, because all of it is loaded into every conversation.
- Never force-push. To bring a PR branch up to date, merge `main` into it.
- Commit messages follow Conventional Commits, scoped by project: `feat(mobile): …`, `fix(api): …`, `chore(ci): …`, `docs(adr): …`.
- Name branches after the work, as `<type>/<short-description>` in lowercase with hyphens, using the commit types: `feat/api-email-verification`, `fix/…`, `chore/…`, `docs/adr-004-authentication`. Never name one after a tool, thread or session; if you were given such a name, rename the branch before its first push.
- When a PR picks up a change that is outside its main purpose (a helper script, an unrelated fix, a docs tweak), list it in a `## Side Quest` section of the PR description, with what it does and how it was checked. This keeps the PR's purpose clear to reviewers.

## Smaller decisions

Choices that are too small for an ADR. Don't reverse one without asking.

| Decision | Reason |
|---|---|
| The API logs through SLF4J with Logback, not Log4j 2 | It is Spring Boot's default, and a small API doesn't need Log4j 2's extra speed |
| A verification link opens a page in the app, which then calls the API with a POST | Email scanners open links in advance and would use up a link that went straight to the API |
| Asking for a password reset link gives the same answer whether or not the email has an account | Unlike sign-up, nobody needs to be told, and it follows the sign-in message |
| CSRF protection is off in the API | Requests carry a Bearer token, and the refresh cookie is `SameSite=Strict` and limited to `/api/v1/auth` |
| A feature's exceptions can go in an `exception` package inside it, as in `auth` | Keeps a large feature package readable |
| Dependabot doesn't update Expo-managed packages, or ESLint and Jest to a new major version | They must match the Expo SDK; TypeScript 7 and ESLint 10 broke linting |
| `expo-doctor` stays a failing check in CI for now | It can fail a PR that didn't change any Expo package when Expo publishes patches; fix it with `npx expo install --check` in `mobile/` |
| The logo is a tuxedo cat beside Berlin's TV tower, in front of a full moon, on dark green (`#0B5D51`) with pink (`#FF8FA3`) | Chosen by Felipe; used by the landing page and the app |
| The app has a light look only, with no dark mode | The landing page has one look, and the app follows it |
| The landing page is published with Cloudflare's `cf` CLI, not by calling Wrangler directly | Cloudflare recommends `cf`; it still uses Wrangler to build the site, so `site/package.json` has both |
| `catzilla.app` is registered at Cloudflare, with DNS records only for the landing page and its email until the app is deployed | `.app` works only over HTTPS, and Cloudflare DNS lets Caddy get a certificate for a server that isn't reachable from the internet |

## Validation

- Use the scripts and checks already defined by each project. Do not invent commands or claim a check passed unless it was run.
  - `mobile/`: `npm run check` (typecheck, lint, format, tests); `npm run build:web` for the web export.
  - `site/`: `npm run check` (a deploy dry run; publishes nothing).
  - `api/`: `./gradlew build` (format check, Error Prone, tests, coverage). Integration tests need Docker and are skipped without it.
- CI (`.github/workflows/ci.yml`) runs the same checks, filtered by path; `ci-ok` is the aggregate required check.
- When a change affects user-facing behavior, validate the relevant platform(s) when the required tooling is available. State any platform that could not be checked.
