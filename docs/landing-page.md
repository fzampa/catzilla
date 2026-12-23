# Landing page for catzilla.app

- **Status:** In progress. The page is built in [`site/`](../site/README.md) and published only at a `workers.dev` test address. [ADR-006](adr/ADR-006-public-landing-page.md) records why it exists and the decisions on code, hosting and domains. The choices for sign-ups and email below are still recommendations.
- **Date:** 2026-12-22

## Goal

A single static page with one job: collecting early-access emails. People can't use Catzilla yet, because it only runs on the home network, so a "Download" or "Get started" button would lead nowhere.

## Page content

1. **Hero:** "Look after your cats, together." Below it, one line on shared feeding, health and weight tracking, an email field, and a phone mockup of the feeding timeline.
2. **The problem:** "Did anyone feed the cat?" Show the answer as a notification: *"Cazé ate 10 g of dry food."*
3. **How it works:** create a Home, invite your people, add your cats.
4. **Features:** feeding schedule and log, cat profiles, and weight history. Label cat sitter access, diary notes and notifications "coming later", in line with the [product vision](product-vision.md).
5. **Close:** a short FAQ (price, platforms, privacy), the email field again, and a privacy policy link.

## Visual direction

- Lean into the name: a giant cat looming over a tiny city, with calm, practical copy.
- The logo and palette are chosen (see "Smaller decisions" in [AGENTS.md](../AGENTS.md)). The app still has Expo's default icon and colours and should adopt them.

## Technical choices

Decided in [ADR-006](adr/ADR-006-public-landing-page.md): plain HTML and CSS in `site/`, hosted on Cloudflare, with `catzilla.app` for this page and `app.catzilla.app` reserved for the app.

Still open:

- **Signups:** a small Cloudflare Worker with a D1 database, or a hosted email form for less maintenance. Either way, include consent text and spam protection.
- **Email:** use one provider for waitlist emails and the app's planned verification emails.

## Remaining steps

1. Deploy to a `workers.dev` test address and review the page on phone and desktop.
2. Add signups and the privacy policy.
3. Connect `catzilla.app` and publish.
