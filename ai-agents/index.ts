import "dotenv/config";
import Fastify from "fastify";
import cors from "@fastify/cors";
import { registerChatRoutes } from "./src/routes/chat";
import { configureOpenRouter } from "./src/services/openrouter-service";

async function main(): Promise<void> {
  configureOpenRouter();

  const app = Fastify({
    logger: true,
  });

  await app.register(cors, {
    origin: process.env.CORS_ORIGIN ?? "http://localhost:8079",
    methods: ["GET", "POST", "PUT", "DELETE", "OPTIONS"],
    credentials: true,
  });

  app.get("/api/v1/app/health", async () => ({
    code: 200,
    message: "Agents service is running",
    data: { status: "ok" },
  }));

  await registerChatRoutes(app);

  const port = Number(process.env.PORT ?? 3000);

  await app.listen({
    port,
    host: "0.0.0.0",
  });

  app.log.info(`Agents service running on port ${port}`);
}

main().catch((err) => {
  console.error(err);
  process.exit(1);
});
