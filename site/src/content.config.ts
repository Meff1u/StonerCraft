import { defineCollection } from 'astro:content';
import { z } from 'astro/zod';
import { docsLoader, i18nLoader } from '@astrojs/starlight/loaders';
import { docsSchema, i18nSchema } from '@astrojs/starlight/schema';
import siteStrings from './content/i18n/en.json';

// Our own UI strings ("sc.*") are declared by the English file; other languages may leave keys out.
const extend = z.object(Object.fromEntries(Object.keys(siteStrings).map((key) => [key, z.string()]))).partial();

export const collections = {
    docs: defineCollection({
        loader: docsLoader(),
        schema: docsSchema({
            // Wiki pages about one block or item name its id; links and the infobox find the page by it.
            extend: z.object({ item: z.string().regex(/^[a-z0-9_.-]+:[a-z0-9_./-]+$/).optional() }),
        }),
    }),
    i18n: defineCollection({ loader: i18nLoader(), schema: i18nSchema({ extend }) }),
};
