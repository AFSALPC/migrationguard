import { readFileSync, readdirSync, existsSync } from "node:fs";
import assert from "node:assert/strict";

const base = "/migrationguard/";
const read = (file) => readFileSync("dist/" + file, "utf8");
const files = readdirSync("dist", { recursive: true });
const pages = files.filter((f) => f.endsWith(".html"));
const titles = new Set();
const required = [
    "404.html",
    "index.html",
    "robots.txt",
    "sitemap-index.xml",
    "social-preview.png",
    "lucide-license.txt",
    "inter-license.txt",
    "jetbrains-mono-license.txt",
];
for (const file of required) assert(files.includes(file), file);
assert.equal(JSON.parse(read("search.json")).length, 21);
assert.equal(pages.length, 23);
for (const file of pages) {
    const html = read(file);
    const title = html.match(/<title>(.*?)<\/title>/)?.[1];
    assert(title && !titles.has(title), file);
    titles.add(title);
    const route = file.replaceAll("\\", "/").replace(/index\.html$/, "");
    const canonical = "https://afsalpc.github.io" + base + route;
    assert(html.includes('<link rel="canonical" href="' + canonical + '"'), file);
    assert(
        html.includes(
            'property="og:image" content="https://afsalpc.github.io/migrationguard/social-preview.png"',
        ),
        file,
    );
    if (file !== "404.html")
        assert(read("sitemap-0.xml").includes("<loc>" + canonical + "</loc>"), file);
    for (const [, link] of html.matchAll(/\s(?:src|href)="([^"]+)"/g)) {
        if (/^(?:https?:|data:|mailto:)/.test(link)) continue;
        const url = new URL(link, "https://afsalpc.github.io" + base + file.replaceAll("\\", "/"));
        assert(url.pathname.startsWith(base), file + " " + link);
        const target =
            decodeURIComponent(url.pathname.slice(base.length)) +
            (url.pathname.endsWith("/") ? "index.html" : "");
        assert(existsSync("dist/" + target), file + " missing " + target);
        if (url.hash)
            assert(
                read(target).includes('id="' + decodeURIComponent(url.hash.slice(1)) + '"'),
                file + " " + link,
            );
    }
}
console.log("Verified " + pages.length + " pages, local links, fragments and resources.");
