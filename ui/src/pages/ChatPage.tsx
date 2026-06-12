import { useEffect, useRef, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { HiPaperAirplane, HiSparkles } from "react-icons/hi2";
import { GiWheat } from "react-icons/gi";
import { sendChatMessage } from "../api/chat";
import { getFarmsByUser } from "../api/farms";
import { useAuth } from "../context/AuthContext";
import { Button } from "../components/ui/Button";
import { CustomSelect } from "../components/ui/CustomSelect";
import { Card } from "../components/ui/Card";
import type { ChatMessage, Farm } from "../types/api";

const SUGGESTIONS = [
  "Mere khet ke liye kaunsi khad achhi hai?",
  "Is season mein kaunsi fasal lagani chahiye?",
  "Aaj mandi mein gehu ka bhav kya hai?",
  "Agle 7 din mein barish ka kya andaaza hai?",
];

export function ChatPage() {
  const { user } = useAuth();
  const [searchParams] = useSearchParams();
  const [farms, setFarms] = useState<Farm[]>([]);
  const [selectedFarmId, setSelectedFarmId] = useState<number | undefined>();
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [input, setInput] = useState("");
  const [conversationId, setConversationId] = useState<string>();
  const [loading, setLoading] = useState(false);
  const bottomRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (!user) return;
    getFarmsByUser(user.id).then((f) => {
      setFarms(f);
      const paramFarmId = searchParams.get("farmId");
      if (paramFarmId) {
        setSelectedFarmId(Number(paramFarmId));
      } else if (f.length === 1) {
        setSelectedFarmId(f[0].id);
      }
    });
  }, [user, searchParams]);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages, loading]);

  const sendMessage = async (text: string) => {
    if (!text.trim() || loading) return;

    const userMsg: ChatMessage = {
      id: crypto.randomUUID(),
      role: "user",
      content: text.trim(),
      timestamp: new Date(),
    };

    setMessages((prev) => [...prev, userMsg]);
    setInput("");
    setLoading(true);

    try {
      const response = await sendChatMessage({
        message: text.trim(),
        farmId: selectedFarmId,
        conversationId,
      });

      setConversationId(response.conversationId);

      const assistantMsg: ChatMessage = {
        id: crypto.randomUUID(),
        role: "assistant",
        content: response.reply,
        timestamp: new Date(),
      };

      setMessages((prev) => [...prev, assistantMsg]);
    } catch (err) {
      const errorMsg: ChatMessage = {
        id: crypto.randomUUID(),
        role: "assistant",
        content:
          err instanceof Error
            ? err.message
            : "Sorry, something went wrong. Please try again.",
        timestamp: new Date(),
      };
      setMessages((prev) => [...prev, errorMsg]);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="mx-auto flex h-[calc(100vh-8rem)] max-w-4xl flex-col">
      <div className="mb-4 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
        <div className="flex items-center gap-3">
          <div className="flex h-11 w-11 items-center justify-center rounded-xl gradient-brand">
            <HiSparkles className="h-5 w-5 text-white" />
          </div>
          <div>
            <h1 className="text-xl font-bold text-slate-900 dark:text-white">
              Kisansathi AI Advisor
            </h1>
            <p className="text-sm text-slate-500">
              Ask about crops, soil, fertilizers & more
            </p>
          </div>
        </div>

        {farms.length > 0 && (
          <CustomSelect
            placeholder="All farms"
            options={[
              { value: "", label: "All farms" },
              ...farms.map((f) => ({
                value: String(f.id),
                label: f.farmName,
                description: `${f.villageName}, ${f.district}`,
              })),
            ]}
            value={selectedFarmId ? String(selectedFarmId) : ""}
            onChange={(value) =>
              setSelectedFarmId(value ? Number(value) : undefined)
            }
            className="w-full sm:w-56"
          />
        )}
      </div>

      <Card className="flex flex-1 flex-col overflow-hidden p-0">
        <div className="flex-1 space-y-4 overflow-y-auto p-4 lg:p-6">
          {messages.length === 0 && (
            <div className="flex h-full flex-col items-center justify-center py-12 text-center">
              <div className="mb-4 flex h-16 w-16 items-center justify-center rounded-2xl bg-brand-100 dark:bg-brand-900/30">
                <GiWheat className="h-8 w-8 text-brand-600 dark:text-brand-400" />
              </div>
              <h3 className="text-lg font-semibold text-slate-800 dark:text-slate-200">
                How can I help your farm today?
              </h3>
              <p className="mt-2 max-w-sm text-sm text-slate-500">
                Ask in Hindi or English. Select a farm for personalized advice.
              </p>
              <div className="mt-6 flex flex-wrap justify-center gap-2">
                {SUGGESTIONS.map((s) => (
                  <button
                    key={s}
                    onClick={() => sendMessage(s)}
                    className="rounded-full border border-border-light px-4 py-2 text-xs text-slate-600 transition-colors hover:border-brand-300 hover:bg-brand-50 dark:border-border-dark dark:text-slate-400 dark:hover:border-brand-700 dark:hover:bg-brand-900/20"
                  >
                    {s}
                  </button>
                ))}
              </div>
            </div>
          )}

          {messages.map((msg) => (
            <div
              key={msg.id}
              className={`flex ${msg.role === "user" ? "justify-end" : "justify-start"}`}
            >
              <div
                className={`max-w-[85%] rounded-2xl px-4 py-3 text-sm leading-relaxed ${
                  msg.role === "user"
                    ? "bg-brand-600 text-white"
                    : "bg-muted-light text-slate-700 dark:bg-muted-dark dark:text-slate-200"
                }`}
              >
                {msg.content}
              </div>
            </div>
          ))}

          {loading && (
            <div className="flex justify-start">
              <div className="flex items-center gap-2 rounded-2xl bg-muted-light px-4 py-3 dark:bg-muted-dark">
                <span className="flex gap-1">
                  <span className="h-2 w-2 animate-bounce rounded-full bg-brand-500 [animation-delay:0ms]" />
                  <span className="h-2 w-2 animate-bounce rounded-full bg-brand-500 [animation-delay:150ms]" />
                  <span className="h-2 w-2 animate-bounce rounded-full bg-brand-500 [animation-delay:300ms]" />
                </span>
                <span className="text-xs text-slate-500">Thinking...</span>
              </div>
            </div>
          )}

          <div ref={bottomRef} />
        </div>

        <div className="border-t border-border-light p-4 dark:border-border-dark">
          <form
            onSubmit={(e) => {
              e.preventDefault();
              sendMessage(input);
            }}
            className="flex gap-2"
          >
            <input
              value={input}
              onChange={(e) => setInput(e.target.value)}
              placeholder="Apna sawaal likhein..."
              disabled={loading}
              className="flex-1 rounded-xl border border-border-light bg-white px-4 py-3 text-sm focus:border-brand-500 focus:outline-none focus:ring-2 focus:ring-brand-500/20 dark:border-border-dark dark:bg-card-dark dark:text-slate-100"
            />
            <Button
              type="submit"
              disabled={!input.trim() || loading}
              icon={<HiPaperAirplane className="h-4 w-4" />}
            >
              Send
            </Button>
          </form>
        </div>
      </Card>
    </div>
  );
}
