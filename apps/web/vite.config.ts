// TypeScript implementation placeholder: apps/web/vite.config.ts
import { defineConfig, loadEnv } from "vite";
import react from "@vitejs/plugin-react";

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, ".", "");

  return {
    plugins: [react()],

    server: {
      host: "0.0.0.0",
      port: Number(env.VITE_DEV_SERVER_PORT ?? 5173),
      strictPort: true,
      open: false,
    },

    preview: {
      host: "0.0.0.0",
      port: Number(env.VITE_PREVIEW_PORT ?? 4173),
      strictPort: true,
    },

    build: {
      target: "es2022",
      sourcemap: mode !== "production",
      outDir: "dist",
      emptyOutDir: true,
    },

    resolve: {
      alias: {
        "@": "/src",
      },
    },

    define: {
      __APP_VERSION__: JSON.stringify(env.npm_package_version ?? "0.1.0"),
    },
  };
});