import { getCollection } from "astro:content";
export const repo = "https://github.com/AFSALPC/migrationguard";
export const base = import.meta.env.BASE_URL;
export const doc = (id: string) => base + "docs/" + id + "/";
export const pages = async () =>
    (await getCollection("docs")).sort((a, b) => a.data.order - b.data.order);
export const start = doc("getting-started");
