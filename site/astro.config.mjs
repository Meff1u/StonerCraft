// @ts-check
import { defineConfig } from 'astro/config';
import starlight from '@astrojs/starlight';

export default defineConfig({
    site: 'https://meff1u.github.io',
    base: '/StonerCraft',
    integrations: [
        starlight({
            title: 'StonerCraft',
            description: 'Grow hemp from wild seeds to premium harvest: a Fabric mod for Minecraft.',
            favicon: '/favicon.png',
            // Link previews (Discord, X). The image needs an absolute URL; docs/art/social.py draws it.
            head: [
                ...Object.entries({
                    'og:image': 'https://meff1u.github.io/StonerCraft/og.png',
                    'og:image:width': '1200',
                    'og:image:height': '630',
                    'og:image:alt': 'StonerCraft: ripe hemp plants of the four strains under a pixel art moai',
                }).map(([property, content]) => ({ tag: /** @type {const} */ ('meta'), attrs: { property, content } })),
                { tag: 'meta', attrs: { name: 'twitter:image', content: 'https://meff1u.github.io/StonerCraft/og.png' } },
                // Discord uses it for the stripe beside the embed
                { tag: 'meta', attrs: { name: 'theme-color', content: '#70a850' } },
            ],
            // The website is English only; translations exist only in the mod
            locales: { root: { label: 'English', lang: 'en' } },
            social: [{ icon: 'github', label: 'GitHub', href: 'https://github.com/Meff1u/StonerCraft' }],
            editLink: { baseUrl: 'https://github.com/Meff1u/StonerCraft/edit/main/site/' },
            customCss: ['./src/styles/custom.css'],
            components: { Footer: './src/components/Footer.astro' },
            sidebar: [
                {
                    label: 'The mod',
                    items: [
                        { slug: 'download' },
                        { slug: 'changelog' },
                        { slug: 'compatibility' },
                        { slug: 'configuration' },
                    ],
                },
                {
                    label: 'Guides',
                    items: [{ slug: 'wiki/getting-started' }, { autogenerate: { directory: 'wiki/guides' } }],
                },
                // Item pages: one folder per group, ordered by sidebar.order in each page.
                {
                    label: 'Plants & harvest',
                    items: [{ autogenerate: { directory: 'wiki/plants' } }],
                },
                {
                    label: 'Strains',
                    items: [{ autogenerate: { directory: 'wiki/strains' } }],
                },
                {
                    label: 'Smoking',
                    items: [{ autogenerate: { directory: 'wiki/smoking' } }],
                },
                {
                    label: 'Kitchen',
                    items: [{ autogenerate: { directory: 'wiki/kitchen' } }],
                },
                {
                    label: 'Growing',
                    items: [{ autogenerate: { directory: 'wiki/growing' } }],
                },
                {
                    label: 'Drying & curing',
                    items: [{ autogenerate: { directory: 'wiki/drying' } }],
                },
                {
                    label: 'Power',
                    items: [{ autogenerate: { directory: 'wiki/power' } }],
                },
                {
                    label: 'Effects',
                    items: [{ autogenerate: { directory: 'wiki/effects' } }],
                },
            ],
        }),
    ],
    vite: {
        // The site reads the mod's files one level up (textures, generated data, changelog).
        server: { fs: { allow: ['..'] } },
    },
});
