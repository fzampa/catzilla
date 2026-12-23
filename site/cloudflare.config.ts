import { defineConfig } from 'cf/config';

export default defineConfig({
  worker: {
    // The Worker's name in Cloudflare.
    name: 'catzilla-site',

    // Which version of Cloudflare's runtime behaviour to use. Change it on purpose, not routinely.
    compatibilityDate: '2026-12-01',

    // Cloudflare creates the DNS records and the HTTPS certificates on deploy. Both addresses
    // serve the same pages; their canonical links tell search engines to list catzilla.app.
    domains: ['catzilla.app', 'www.catzilla.app'],

    // Only the domains above serve the site. This also turns off workers.dev preview addresses.
    workersDev: false,
  },
});
