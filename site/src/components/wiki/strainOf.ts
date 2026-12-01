/** The strain of the current page, from its `strain` frontmatter. */
export function strainOf(locals: App.Locals): string {
    const strain = (locals.starlightRoute.entry.data as { strain?: string }).strain;
    if (!strain) throw new Error('[wiki] Strain component on a page without `strain` in its frontmatter');
    return strain;
}
