This is an Expo/React Native mobile application. Prioritize mobile-first patterns, performance, and cross-platform compatibility.

Repo-wide rules are in [../AGENTS.md](../AGENTS.md). The first target is the web build on a phone over the home network; iOS and Android come later from the same code.

## Catzilla conventions

- **Layout under `src/`:**
  - `app/`: Expo Router routes only. Keep screens thin.
  - `features/<feature>/`: components and hooks for one feature.
  - `domain/`: business rules as plain TypeScript. No React or React Native imports, so it stays unit-testable and portable.
  - `ui/`: small presentational building blocks shared by features (buttons, fields, colours). No API calls or business rules.
  - `api/`: HTTP client code. Call the API through `getJson` and friends, not raw `fetch` in components.
  - `config/`: runtime configuration from `EXPO_PUBLIC_*` variables (see `.env.example`). These are inlined into the bundle, so never put secrets in them.
- **API paths** start with `/api` (for example `/api/actuator/health`). With `EXPO_PUBLIC_API_URL` empty, the web build calls the same origin, which is what the Caddy proxy in `infra/` serves.
- **Tests** sit next to the code as `*.test.ts(x)` and use Jest (`jest-expo`) and React Native Testing Library.
- **Formatting** is Prettier (`.prettierrc.json`); ESLint uses `eslint-config-expo` with `eslint-config-prettier`.
- Before finishing, run `npm run check`. Also run `npm run build:web` when routing, config or dependencies change.

## Visual style

The app looks like the public landing page in `site/`. This applies to every new or changed screen.

- **Source:** the palette, typeface and shapes come from `site/public/styles.css`. `src/ui/theme.ts` holds the app's copy. Don't write hex values, font names or corner radii in screens and features; use `colors`, `radius` and the components in `src/ui/`.
- **Text:** use `Text` from `@/ui/text`, not React Native's, which falls back to the system font. Pick a `variant` (`display`, `title`, `lead`, `body`, `label`, `caption`) and a `tone`. Headings are extra bold with tight letter spacing.
- **Pages:** a green (`brand`) header with the logo and name, then a pale (`background`) page that starts with a `title`. Group content in a white `Card`. A full green page (`<Screen tone="brand">`) is for welcome moments, not for everyday screens.
- **Buttons:** one pink `primary` button per page for the main action, with dark text, never white. Everything else is `secondary`, or `secondaryOnBrand` on green.
- **Colour use:** pink is for actions and small highlights, mint (`subtle`) for finished or quiet items. Errors use `error`, never the brand pink. Keep text at a contrast of at least 4.5:1.
- **Drawings:** flat shapes in the palette, based on the logo: the tuxedo cat, the moon, the TV tower and the skyline.
- **Font:** `assets/fonts/BricolageGrotesque.ttf` is the landing page's variable font converted from WOFF2 to TTF, because Expo supports only TTF and OTF on every platform. It has only Latin characters, which cover English, German and Portuguese.
- **Icons:** the PNG icons and splash image are drawn from `site/public/logo.svg` and `favicon.svg`. Redo them if the logo changes. The SVGs in `assets/images/` use `<ellipse>` for the eyes, because iOS can draw compact arc paths wrongly.

## Expo has changed — do not trust your training data

Expo ships breaking changes every SDK release. APIs you remember are likely renamed, moved, or removed. Before writing any code that touches an Expo, EAS, or React Native API:

1. Read the major version of the `expo` package in `package.json`.
2. Fetch the matching versioned docs: `https://docs.expo.dev/versions/v<major>.0.0/`
3. For anything else, fetch https://docs.expo.dev/llms.txt — an index of all Expo docs with corrections to common LLM misconceptions. Follow its links to the specific page you need; never answer from memory.

## Commands

Use `bunx` instead of `npx` if the project uses bun (`bun.lock` present).

```bash
npx expo install <package>  # ALWAYS use instead of npm/yarn/pnpm/bun add — resolves SDK-compatible versions
npx expo start              # start the dev server
npx expo lint               # lint
npx tsc --noEmit            # typecheck
npx expo-doctor             # diagnose dependency and config issues
npx expo install --fix      # fix incompatible package versions
```

Run lint and typecheck before declaring any task done.

## Navigation & Routing

- Use **Expo Router** for all navigation. Routes live in `src/app/` — every file there is a screen, `_layout.tsx` files define navigators. Keep non-route code (components, hooks, utils) outside `src/app/`.
- Import `Link`, `router`, and `useLocalSearchParams` from `expo-router`.
- Docs: https://docs.expo.dev/router/introduction.md

## Building with EAS

Use EAS to build, sign, and submit the app in the cloud (`eas build`, `eas submit`) and to ship over-the-air updates (`eas update`) — no local Xcode or Android Studio required. Run EAS CLI as `bunx eas-cli <command>` in Bun projects, or `npx eas-cli@latest <command>` otherwise; substitute that for bare `eas` in docs examples.
Docs: https://docs.expo.dev/eas/index.md

## Rules

- If `ios/` and `android/` directories do not exist, they are generated (Continuous Native Generation). Never create or edit them by hand — configure native behavior in `app.json` and config plugins.
- Expo Go only includes its bundled native modules. After adding a library with native code, the app needs a development build: `npx expo run:ios|android` locally, or `eas build --profile development`.
- Prefer recommended Expo modules over third-party libraries, and check your available skills before adding dependencies. Docs: https://docs.expo.dev/versions/latest/index.md
