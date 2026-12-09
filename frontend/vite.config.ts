import netlify from "@netlify/vite-plugin-tanstack-start";
import tailwindcss from "@tailwindcss/vite";
import { devtools } from "@tanstack/devtools-vite";
import { tanstackStart } from "@tanstack/react-start/plugin/vite";
import viteReact from "@vitejs/plugin-react";
import { defineConfig } from "vite";

const backendTarget =
	process.env.VITE_RAG_BACKEND_URL || "http://localhost:8080";
const isGithubPages = process.env.GITHUB_PAGES === "true";
const useNetlify = process.env.NETLIFY === "true" && !isGithubPages;
const rawBase = process.env.VITE_BASE_PATH || "/";
const normalizedBase = rawBase.endsWith("/") ? rawBase : `${rawBase}/`;

const config = defineConfig({
	base: isGithubPages ? normalizedBase : "/",
	resolve: { tsconfigPaths: true },
	server: {
		proxy: {
			"/api": {
				target: backendTarget,
				changeOrigin: true,
			},
		},
	},
	preview: {
		proxy: {
			"/api": {
				target: backendTarget,
				changeOrigin: true,
			},
		},
	},
	plugins: [
		devtools(),
		...(useNetlify ? [netlify()] : []),
		tailwindcss(),
		tanstackStart(
			isGithubPages
				? {
						spa: {
							enabled: true,
						},
					}
				: undefined,
		),
		viteReact(),
	],
});

export default config;
