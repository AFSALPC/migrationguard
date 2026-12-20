import { pages, doc } from "../lib";
export async function GET() {
    const data = (await pages()).map(({ id, data, body }) => ({
        title: data.title,
        group: data.group,
        href: doc(id),
        text: (data.description + " " + body).toLowerCase(),
    }));
    return Response.json(data);
}
