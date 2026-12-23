import { defineWranglerConfig } from 'wrangler/experimental-config';

// cf builds the site with Wrangler, and this is the only setting that needs.
export default defineWranglerConfig({
  // Publish this folder exactly as it is.
  assetsDirectory: './public',
});
