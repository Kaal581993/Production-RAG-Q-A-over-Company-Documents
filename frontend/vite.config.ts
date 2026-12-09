import netlify from "@netlify/vite-plugin-tanstack-start";
import tailwindcss from "@tailwindcss/vite";
import { devtools } from "@tanstack/devtools-vite";
import { tanstackStart } from "@tanstack/react-start/plugin/vite";
import viteReact from "@vitejs/plugin-react";
import { defineConfig } from "vite";

const backendTarget =
	process.env.VITE_RAG_BACKEND_URL || "http://localhost:8080";

const config = defineConfig({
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
	plugins: [devtools(), netlify(), tailwindcss(), tanstackStart(), viteReact()],
});

export default config;
