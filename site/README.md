# Site: catzilla.app landing page

One static page that collects early-access interest. The plan is in [docs/landing-page.md](../docs/landing-page.md), and the reasons are in [ADR-006](../docs/adr/ADR-006-public-landing-page.md).

The page itself has no build step: `public/` is exactly what gets published. `package.json` is only there for the Cloudflare CLI (`cf`), which publishes it.

## Run it

From the repository root:

```bash
python3 -m http.server 8000 -d site/public
```

Open `http://localhost:8000`.

## Publish it

The site runs on Cloudflare Workers as static files. From `site/`:

```bash
npm ci
npm run check
npx cf auth login
npm run deploy
```

`npm run check` prepares a deploy without publishing it. Signing in is needed once per computer. `npm run deploy` publishes to the `workers.dev` test address and prints it. `catzilla.app` isn't attached yet.

`npm run deploy` stops while a page still has a `[Placeholder]`. Always deploy with it, because `npx cf deploy` skips that check.

`npm run dev` serves the page the way Cloudflare does, including `_headers`.

## Files

| File | What it is |
|---|---|
| `public/index.html`, `styles.css` | The page. Colours are CSS variables at the top of `styles.css` |
| `public/privacy/index.html` | The privacy policy, at `/privacy/` |
| `public/imprint/index.html` | The imprint (Impressum), at `/imprint/` |
| `public/signup.js` | Tells people sign-ups aren't open yet. Replaced when the sign-up endpoint exists |
| `public/logo.svg` | The logo |
| `public/skyline.svg` | The buildings at the bottom of the hero, repeated sideways to fill wide screens |
| `public/favicon.svg` | The cat's head only, because the full logo blurs in a browser tab |
| `public/apple-touch-icon.png`, `link-preview.png` | Drawn from the logo; redo them if it changes |
| `public/_headers` | Keeps the `workers.dev` test address out of search engines |
| `public/fonts/` | Bricolage Grotesque with its licence. Served from here so visitors' browsers don't contact a font service |
| `check-placeholders.js` | Stops `npm run deploy` while a page has placeholders |
| `cloudflare.config.ts` | The Worker's name and settings in Cloudflare |
| `wrangler.config.ts` | Tells Wrangler, which `cf` uses to build the site, which folder to publish |

## Before publishing on `catzilla.app`

The privacy policy and the imprint still have `[bracketed]` placeholders. The full list is under "Remaining steps" in [docs/landing-page.md](../docs/landing-page.md#remaining-steps).
