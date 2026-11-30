/** The id a wiki component is about: its own prop, or the page's `item` frontmatter. */
export function itemIdOf(locals: App.Locals, prop: string | undefined): string {
    const id = prop ?? (locals.starlightRoute.entry.data as { item?: string }).item;
    if (!id) throw new Error('[wiki] Wiki component used without an id on a page without `item` in its frontmatter');
    return id;
}
