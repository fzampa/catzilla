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

The test deploy on `workers.dev` is done. Before `catzilla.app` goes public:

1. **Limit who can see the test address.** Put it behind Cloudflare Access or take it offline, because it is public without a finished privacy policy or imprint. Until then, don't deploy the drafts of either: they still have `[bracketed]` placeholders.
2. **Get a service address.** It has to accept legal documents on the owner's behalf and allow use in an imprint; get both confirmed in writing. A PO box isn't enough, and simple mail forwarding may not be. Don't use a home address.
3. **Set up `pspsps@catzilla.app`** with Cloudflare Email Routing, and send it a test email from another account.
4. **Finish the [privacy policy](../site/public/privacy/index.html).** Fill in the name and service address, and have the text reviewed.
5. **Finish the [imprint](../site/public/imprint/index.html).** Fill in the placeholders, and link it in the footer of every new page. For one person without a company, [§ 5 DDG](https://www.gesetze-im-internet.de/ddg/__5.html) asks for:
   - full name and the service address
   - the email address, plus a second quick way to reach the owner, such as a phone number or a contact form
   - a VAT ID or business ID (*Wirtschafts-Identifikationsnummer*), only if there is one
   - the trade register and number, only if registered
6. **Add signups,** and describe them in the privacy policy in the same change: what is stored and where, that consent is the legal basis (Art. 6(1)(a) GDPR), how to withdraw it, when addresses are deleted, and every provider that handles them. Link the policy next to the form. Recommended: a confirmation email before an address counts, and a D1 database created with `--jurisdiction eu`, which can't be changed later.
7. **Connect `catzilla.app`** and publish.
