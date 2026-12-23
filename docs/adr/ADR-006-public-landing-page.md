# ADR-006: A separate public landing page

- **Status:** Accepted
- **Date:** 2026-12-22

## Context

[ADR-001](ADR-001-platform-framework.md) treats the browser build as an app for the home network, not a public site, and asks to revisit that if a public website is needed. Catzilla now needs one public page: people outside the home can't use the app yet, and we want to know who is interested before building the native apps.

## Decision

- **`catzilla.app` serves a landing page that is separate from the app.** Its one job is collecting early-access emails. The full plan is in [landing-page.md](../landing-page.md).
- **It lives in `site/` as plain HTML and CSS**, without a framework or build step.
- **It is hosted on Cloudflare**, where the domain is registered, not on the home server.
- **`app.catzilla.app` is reserved for the app**, with its API under `/api` on the same origin, so the sign-in cookie and CORS rules of [ADR-004](ADR-004-authentication.md) stay as they are.

ADR-001 still holds for the app.

## Consequences

- The page can go live before the app is deployed, and stays up when the home network is down.
- The page and the app share no code. The logo and colours have to be kept in step by hand.
- Publishing needs a place to store sign-ups, consent text, spam protection and a privacy policy first.
- If the site grows to several pages, such as translations with shared parts, a static site generator like Astro becomes worth its toolchain.

## Alternatives considered

- **The app's welcome screen as the landing page.** Less to maintain, but the Expo web export is a single-page app: slower to load, and weak for search and link previews. It would also tie the page to the app's deployment.
- **Serving the page from the home server.** It would expose the home network to visitors and go down with it.
