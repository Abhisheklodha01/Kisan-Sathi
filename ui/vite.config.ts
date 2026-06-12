import { defineConfig, loadEnv } from "vite";
import react from "@vitejs/plugin-react";
import tailwindcss from "@tailwindcss/vite";

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), "");
  const apiHost = env.VITE_API_HOST || "localhost";
  const apiPort = env.VITE_API_PORT || env.SERVER_PORT || "8079";
  const apiProxyTarget =
    env.VITE_API_PROXY_TARGET || `http://${apiHost}:${apiPort}`;

  return {
    plugins: [react(), tailwindcss()],
    server: {
      port: Number(env.VITE_PORT || 5173),
      proxy: {
        "/kisansathi": {
          target: apiProxyTarget,
          changeOrigin: true,
        },
      },
    },
  };
});
