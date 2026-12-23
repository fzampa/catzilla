# Site: catzilla.app landing page

One static page that collects early-access interest. The plan is in [docs/landing-page.md](../docs/landing-page.md), and the reasons are in [ADR-006](../docs/adr/ADR-006-public-landing-page.md).

There is no build step: `public/` is exactly what gets published.

## Run it

From the repository root:

```bash
python3 -m http.server 8000 -d site/public
```

Open `http://localhost:8000`.

## Files

| File | What it is |
|---|---|
| `public/index.html`, `styles.css` | The page. Colours are CSS variables at the top of `styles.css` |
| `public/signup.js` | Tells people sign-ups aren't open yet. Replaced when the sign-up endpoint exists |
| `public/logo.svg` | The logo |
| `public/skyline.svg` | The buildings at the bottom of the hero, repeated sideways to fill wide screens |
| `public/favicon.svg` | The cat's head only, because the full logo blurs in a browser tab |
| `public/apple-touch-icon.png`, `link-preview.png` | Drawn from the logo; redo them if it changes |
| `public/fonts/` | Bricolage Grotesque with its licence. Served from here so visitors' browsers don't contact a font service |

## Before publishing

- Store sign-ups, with consent text and spam protection.
- Add the privacy policy and link it from the page.
