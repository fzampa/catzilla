// Runs before `npm run deploy` and stops it while a page still has a [Placeholder],
// so an unfinished privacy policy or imprint can't be published by accident.
import { globSync, readFileSync } from 'node:fs';

const found = globSync('public/**/*.html').flatMap((file) =>
  readFileSync(file, 'utf8')
    .split('\n')
    .flatMap((line, index) =>
      (line.match(/\[[A-Z][^\]]*\]/g) ?? []).map((text) => `  ${file}:${index + 1} ${text}`),
    ),
);

if (found.length > 0) {
  console.error(`Not deploying. Fill in these placeholders first:\n${found.join('\n')}`);
  process.exit(1);
}
