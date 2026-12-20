const root = document.documentElement;
const theme = document.querySelector<HTMLButtonElement>(".theme")!;
const system = matchMedia("(prefers-color-scheme: dark)");
function syncTheme() {
    theme.setAttribute("aria-pressed", String(root.dataset.theme === "dark"));
}
syncTheme();
theme.onclick = () => {
    root.dataset.theme = root.dataset.theme === "dark" ? "light" : "dark";
    syncTheme();
    try {
        localStorage.setItem("mg-theme", root.dataset.theme);
    } catch {}
};
system.onchange = () => {
    try {
        if (localStorage.getItem("mg-theme")) return;
    } catch {}
    root.dataset.theme = system.matches ? "dark" : "light";
    syncTheme();
};

const search = document.querySelector<HTMLDialogElement>("#search")!;
const field = search.querySelector("input")!;
const list = document.getElementById("results")!;
type Item = { title: string; href: string; text: string; group: string };
let items: Item[] = [];
function results() {
    const terms = field.value.trim().toLowerCase().split(/\s+/);
    list.replaceChildren();
    const hits = items
        .filter((p) => terms.every((t) => (p.title.toLowerCase() + " " + p.text).includes(t)))
        .sort(
            (a, b) =>
                Number(b.title.toLowerCase().includes(terms[0])) -
                Number(a.title.toLowerCase().includes(terms[0])),
        );
    for (const item of hits) {
        const link = document.createElement("a");
        link.href = item.href;
        link.textContent = item.title;
        const group = document.createElement("small");
        group.textContent = item.group;
        link.append(group);
        list.append(link);
    }
    if (!hits.length) list.textContent = "No matching guides. Try a command or SQLState.";
    list.scrollTop = 0;
}
async function showSearch() {
    if (!search.open) search.showModal();
    field.focus();
    field.select();
    if (!items.length) {
        list.textContent = "Loading guides…";
        try {
            items = await (await fetch(search.dataset.url!)).json();
        } catch {
            list.textContent = "Could not load the search index. Close and try again.";
            return;
        }
    }
    results();
}
document.querySelector<HTMLButtonElement>(".search-button")!.onclick = showSearch;
if (/Mac|iPhone|iPad/.test(navigator.userAgent)) document.querySelector("kbd")!.textContent = "⌘ K";
search.querySelector("button")!.onclick = () => search.close();
search.onclick = (e) => {
    if (e.target === search) search.close();
};
field.oninput = results;
search.onkeydown = (e) => {
    const links = Array.from(list.querySelectorAll("a"));
    const index = links.findIndex((a) => a === document.activeElement);
    if (e.key === "Enter" && index === -1 && e.target === field) links[0]?.click();
    if (["ArrowDown", "ArrowUp"].includes(e.key)) {
        e.preventDefault();
        (links[index + (e.key === "ArrowDown" ? 1 : -1)] ?? field).focus();
    }
};
document.addEventListener("keydown", (e) => {
    if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "k") {
        e.preventDefault();
        showSearch();
    }
});
for (const trigger of document.querySelectorAll<HTMLButtonElement>(
    "[aria-controls]:not([role=tab])",
)) {
    const panel = document.getElementById(trigger.getAttribute("aria-controls")!)!;
    function toggle(open: boolean) {
        trigger.setAttribute("aria-expanded", String(open));
        panel.classList.toggle("visible-panel", open);
    }
    trigger.onclick = (event) => {
        const open = !panel.classList.contains("visible-panel");
        toggle(open);
        if (open && event.detail === 0) panel.querySelector("a")?.focus();
    };
    document.addEventListener("click", (e) => {
        if (
            !trigger.contains(e.target as Node) &&
            (!panel.contains(e.target as Node) || (e.target as Element).closest("a"))
        )
            toggle(false);
    });
    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape" && panel.classList.contains("visible-panel")) {
            toggle(false);
            trigger.focus();
        }
    });
    panel.addEventListener("focusout", (e) => {
        if (
            e.relatedTarget &&
            !panel.contains(e.relatedTarget as Node) &&
            e.relatedTarget !== trigger
        )
            toggle(false);
    });
}
for (const container of document.querySelectorAll("[data-tabs]")) {
    const tabs = Array.from(container.querySelectorAll<HTMLButtonElement>("[role=tab]"));
    function activate(selected: number) {
        tabs.forEach((tab, i) => {
            tab.tabIndex = i === selected ? 0 : -1;
            tab.setAttribute("aria-selected", String(i === selected));
            document.getElementById(tab.getAttribute("aria-controls")!)!.hidden = i !== selected;
        });
    }
    activate(0);
    tabs.forEach((tab, i) => {
        tab.onclick = () => activate(i);
        tab.onkeydown = (e) => {
            const next = (
                {
                    ArrowRight: (i + 1) % tabs.length,
                    ArrowLeft: (i + tabs.length - 1) % tabs.length,
                    Home: 0,
                    End: tabs.length - 1,
                } as Record<string, number>
            )[e.key];
            if (next !== undefined) {
                e.preventDefault();
                activate(next);
                tabs[next].focus();
            }
        };
    });
}
for (const pre of document.querySelectorAll("pre")) {
    const box = document.createElement("div");
    box.className = "codebox";
    const button = document.createElement("button");
    button.className = "copy";
    button.dataset.copy = pre.textContent ?? "";
    button.setAttribute("aria-label", "Copy code");
    button.textContent = "Copy";
    pre.before(box);
    box.append(pre, button);
}
for (const button of document.querySelectorAll<HTMLButtonElement>(".copy")) {
    const initial = button.innerHTML;
    button.setAttribute("aria-live", "polite");
    button.onclick = async () => {
        try {
            await navigator.clipboard.writeText(button.dataset.copy!);
            button.textContent = "Copied!";
        } catch {
            button.textContent = "Select to copy";
        }
        setTimeout(() => (button.innerHTML = initial), 1600);
    };
}
const headings = document.querySelectorAll<HTMLElement>(".prose :is(h2,h3)[id]");
for (const h of headings) {
    const a = document.createElement("a");
    a.href = "#" + h.id;
    a.setAttribute("aria-label", "Link to " + h.textContent);
    a.textContent = "#";
    h.append(a);
}
const toc = document.querySelectorAll<HTMLAnchorElement>(".toc a");
function highlight() {
    let current = toc[0];
    for (const a of toc) {
        if (
            (document.getElementById(decodeURIComponent(a.hash.slice(1)))?.getBoundingClientRect()
                .top ?? Infinity) < 145
        )
            current = a;
    }
    for (const a of toc) a.classList.toggle("current", a === current);
}
if (toc.length) {
    highlight();
    addEventListener("scroll", highlight, { passive: true });
}
const sidebar = document.getElementById("sidebar");
const selected = sidebar?.querySelector<HTMLElement>("[aria-current]");
if (sidebar && selected)
    sidebar.scrollTop = Math.max(0, selected.offsetTop - sidebar.clientHeight / 2);
