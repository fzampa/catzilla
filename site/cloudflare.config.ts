import { defineConfig } from 'cf/config';

export default defineConfig({
  worker: {
    // The Worker's name in Cloudflare, and the first part of its workers.dev address.
    name: 'catzilla-site',

    // Which version of Cloudflare's runtime behaviour to use. Change it on purpose, not routinely.
    compatibilityDate: '2026-12-01',

    // Serve the site at a test address, https://catzilla-site.<account>.workers.dev.
    // catzilla.app is not attached yet: see "Before publishing on catzilla.app" in README.md.
    workersDev: true,
  },
});
