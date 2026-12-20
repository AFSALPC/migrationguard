# MigrationGuard documentation site

Use Node.js 24 and npm from a full repository checkout. The static site builds independently of Java, Maven and Docker.

```sh
cd website
npm ci
npm run check
npm run build
npm run preview -- --host 127.0.0.1
```

Open [the local preview](http://127.0.0.1:4321/migrationguard/). For live template and style changes, use `npm run dev`. The production base is `/migrationguard/`.

## Updating content

Edit the repository guides, example SQL and workflow files at their original paths. The predev, precheck and prebuild scripts run `scripts/prepare.mjs` to generate the Markdown collection and copy the original social image and font and icon licenses. Restart the dev server after changing source documentation. The script contains the page order, additional walkthroughs and links between guides. Never edit generated Markdown directly.

Astro validates the collection schema, renders highlighted code and generates a local search index. The browser only fetches that index when search opens. The terminal switches between simulated examples and has no database connection.

## Verification

The production build checks page counts, unique titles, canonical and social URLs, sitemap entries, local resources and fragments. Test the narrow and wide layouts in both themes. Use Ctrl+K or Cmd+K, search for 23502 and press Enter. Check keyboard tab selection, copied commands, theme persistence, drawer navigation and the custom 404.

## Deployment control

The [website workflow](../.github/workflows/website.yml) runs checks on pull requests and pushes to main. Neither event publishes the site. After review and separate authorization, configure GitHub Pages to use GitHub Actions, limit the github-pages environment to main and configure required reviewers where available. Manually run **Documentation website** from main with the publish input selected. Only this path uploads and deploys the static site. Verify the base URL, nested documentation, search and unknown routes after deployment.
