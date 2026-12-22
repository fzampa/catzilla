# Landing page for catzilla.app

- **Status:** Proposal. The page content is the agreed starting point; the visual direction and technical choices are recommendations, not decisions yet.
- **Date:** 2026-12-22

## Goal

A single static page with one job: collecting early-access emails. People can't use Catzilla yet, because it only runs on the home network, so a "Download" or "Get started" button would lead nowhere.

## Page content

1. **Hero:** "Look after your cats, together." Below it, one line on shared feeding, health and weight tracking, an email field, and a phone mockup of the feeding timeline.
2. **The problem:** "Did anyone feed the cat?" Show the answer as a notification: *"Garfield ate 10 g of dry food."*
3. **How it works:** create a Home, invite your people, add your cats.
4. **Features:** feeding schedule and log, cat profiles, and weight history. Label cat sitter access, diary notes and notifications "coming later", in line with the [product vision](product-vision.md).
5. **Close:** a short FAQ (price, platforms, privacy), the email field again, and a privacy policy link.

## Visual direction

- Lean into the name: a giant cat looming over a tiny city, with calm, practical copy.
- The app icon and splash colours look like Expo's defaults. Choose a logo and palette first, and use them in the app too.

## Technical recommendations

- **Code:** plain HTML and CSS, or Astro if more pages are expected, in a new `site/` folder with its own toolchain. Not Expo: the web export is a single-page app, which is slower to load and weaker for SEO and link previews.
- **Hosting:** Cloudflare, where `catzilla.app` is registered. The domain has no address record yet.
- **Signups:** a small Cloudflare Worker with a D1 database, or a hosted email form for less maintenance. Either way, include consent text and spam protection.
- **Email:** use one provider for waitlist emails and the app's planned verification emails.
- **Domains:** `catzilla.app` for this page; reserve `app.catzilla.app` for the product, with its API under `/api` on the same origin.

## Before building

- [AGENTS.md](../AGENTS.md) says not to add public-site infrastructure without a product reason. If the page goes ahead, record the reason (for example, validating demand before the native apps) in a short ADR and update that line.
- Decide where this fits among the current next steps: resending verification links, the `/verify-email` page, a real email sender, then Homes.

## Suggested order

1. Choose the logo and palette.
2. Build the page locally with sample cat data in the mockup, and review it on phone and desktop.
3. Add signups and the privacy policy.
4. Connect the domain and publish.
