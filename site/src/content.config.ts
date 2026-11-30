import { defineCollection } from 'astro:content';
import { z } from 'astro/zod';
import { docsLoader, i18nLoader } from '@astrojs/starlight/loaders';
import { docsSchema, i18nSchema } from '@astrojs/starlight/schema';
import siteStrings from './content/i18n/en.json';

// Our own UI strings ("sc.*") are declared by the English file; other languages may leave keys out.
const extend = z.object(Object.fromEntries(Object.keys(siteStrings).map((key) => [key, z.string()]))).partial();

const id = z.string().regex(/^[a-z0-9_.-]+:[a-z0-9_./-]+$/);

export const collections = {
    docs: defineCollection({
        loader: docsLoader(),
        schema: docsSchema({
            // Wiki pages about one block, item or effect name its id; links and the infobox find the page by it.
            // `variants` are further ids the same page covers (the lit joint on the joint page).
            extend: z.object({ item: id.optional(), variants: z.array(id).optional(), effect: id.optional() }),
        }),
    }),
    i18n: defineCollection({ loader: i18nLoader(), schema: i18nSchema({ extend }) }),
};
