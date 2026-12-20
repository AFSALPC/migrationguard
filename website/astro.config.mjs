import { defineConfig } from "astro/config";
import tailwind from "@tailwindcss/vite";
import sitemap from "@astrojs/sitemap";

export default defineConfig({
    site: "https://afsalpc.github.io",
    base: "/migrationguard/",
    trailingSlash: "always",
    output: "static",
    integrations: [sitemap()],
    vite: { plugins: [tailwind()], css: { postcss: { plugins: [] } } },
    markdown: { shikiConfig: { theme: "github-dark" } },
});
