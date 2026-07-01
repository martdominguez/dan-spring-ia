"use client";

import { useChat } from "@ai-sdk/react";
import { DefaultChatTransport } from "ai";
import { Bot, Loader2, Send, Square, Wrench } from "lucide-react";
import { useEffect, useRef, useState } from "react";
import ReactMarkdown from "react-markdown";
import remarkGfm from "remark-gfm";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";

const suggestedPrompts = [
  "I want to learn Kubernetes.",
  "Recommend books about Spring.",
  "What should I read after Clean Code?",
  "Summarize this book.",
  "Find beginner Java books.",
];

export function AssistantWorkspace() {
  const [input, setInput] = useState("");
  const bottomRef = useRef(null);
  const { messages, sendMessage, stop, status, error } = useChat({
    transport: new DefaultChatTransport({ api: "/api/chat" }),
  });

  const busy = status === "submitted" || status === "streaming";

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: "smooth", block: "end" });
  }, [messages, status]);

  function submitPrompt(prompt) {
    const text = prompt.trim();
    if (!text || busy) return;
    sendMessage({ text });
    setInput("");
  }

  return (
    <div className="grid gap-4 xl:grid-cols-[1fr_340px]">
      <Card className="min-h-[640px]">
        <CardHeader>
          <CardTitle className="flex items-center gap-2"><Bot size={18} /> Conversational assistant</CardTitle>
        </CardHeader>
        <CardContent className="flex h-[620px] flex-col gap-4">
          <div className="flex-1 overflow-y-auto rounded-md border border-border bg-white p-4">
            {messages.length ? (
              <div className="grid gap-4">
                {messages.map((message) => <ChatMessage key={message.id} message={message} />)}
                {busy ? <StreamingIndicator /> : null}
                <div ref={bottomRef} />
              </div>
            ) : (
              <EmptyState onPrompt={submitPrompt} />
            )}
          </div>
          {error ? <p className="rounded-md bg-red-50 p-3 text-sm text-destructive">{error.message}</p> : null}
          <form
            className="grid gap-2 sm:grid-cols-[1fr_auto]"
            onSubmit={(event) => {
              event.preventDefault();
              submitPrompt(input);
            }}
          >
            <textarea
              value={input}
              onChange={(event) => setInput(event.target.value)}
              placeholder="Ask about your library, learning goals, summaries, tags, or ISBN metadata..."
              className="min-h-20 resize-none rounded-md border border-border px-3 py-2 text-sm"
              onKeyDown={(event) => {
                if (event.key === "Enter" && !event.shiftKey) {
                  event.preventDefault();
                  submitPrompt(input);
                }
              }}
            />
            <div className="flex gap-2 sm:flex-col">
              <Button type="submit" disabled={busy || !input.trim()}><Send size={16} /> Send</Button>
              <Button type="button" variant="outline" disabled={!busy} onClick={stop}><Square size={16} /> Stop</Button>
            </div>
          </form>
        </CardContent>
      </Card>
      <Card>
        <CardHeader><CardTitle>Suggested prompts</CardTitle></CardHeader>
        <CardContent className="grid gap-3">
          {suggestedPrompts.map((prompt) => (
            <Button key={prompt} type="button" variant="outline" className="h-auto justify-start whitespace-normal text-left" disabled={busy} onClick={() => submitPrompt(prompt)}>
              {prompt}
            </Button>
          ))}
          <div className="rounded-md border border-border bg-muted p-3 text-xs text-muted-foreground">
            The assistant can call intelligence-service tools, but it cannot write catalog data. Use Books or Import to save changes.
          </div>
        </CardContent>
      </Card>
    </div>
  );
}

function EmptyState({ onPrompt }) {
  return (
    <div className="grid h-full place-items-center text-center">
      <div className="grid max-w-xl gap-4">
        <Bot className="mx-auto text-primary" size={40} />
        <div>
          <h2 className="text-lg font-semibold">Ask with natural language</h2>
          <p className="mt-1 text-sm text-muted-foreground">
            The assistant streams answers and uses tools backed by book-intelligence-service for catalog-aware work.
          </p>
        </div>
        <div className="flex flex-wrap justify-center gap-2">
          {suggestedPrompts.slice(0, 3).map((prompt) => (
            <Button key={prompt} type="button" variant="secondary" size="sm" onClick={() => onPrompt(prompt)}>
              {prompt}
            </Button>
          ))}
        </div>
      </div>
    </div>
  );
}

function ChatMessage({ message }) {
  const isUser = message.role === "user";
  return (
    <article className={`grid gap-2 ${isUser ? "justify-items-end" : "justify-items-start"}`}>
      <div className={`max-w-[88%] rounded-lg border px-4 py-3 text-sm ${isUser ? "border-primary bg-[#e9f5f2]" : "border-border bg-card"}`}>
        <div className="mb-2 text-xs font-medium uppercase text-muted-foreground">{isUser ? "You" : "Assistant"}</div>
        <div className="grid gap-3">
          {message.parts?.map((part, index) => <MessagePart key={`${message.id}-${index}`} part={part} />)}
        </div>
      </div>
    </article>
  );
}

function MessagePart({ part }) {
  if (part.type === "text") {
    return (
      <div className="prose prose-sm max-w-none">
        <ReactMarkdown remarkPlugins={[remarkGfm]}>{part.text}</ReactMarkdown>
      </div>
    );
  }

  if (part.type?.startsWith("tool-")) {
    return <ToolInvocation part={part} />;
  }

  return null;
}

function ToolInvocation({ part }) {
  const toolName = part.type.replace("tool-", "");
  const label = toolLabels[toolName] || toolName;

  return (
    <div className="rounded-md border border-amber-200 bg-amber-50 p-3 text-amber-950">
      <div className="flex items-center gap-2 text-sm font-medium">
        <Wrench size={16} />
        {label}
      </div>
      {part.state === "input-streaming" ? <p className="mt-2 text-xs">Preparing tool input...</p> : null}
      {part.state === "input-available" ? (
        <pre className="mt-2 max-h-32 overflow-auto rounded bg-white/70 p-2 text-xs">{JSON.stringify(part.input, null, 2)}</pre>
      ) : null}
      {part.state === "output-available" ? (
        <details className="mt-2">
          <summary className="cursor-pointer text-xs font-medium">Tool result returned</summary>
          <pre className="mt-2 max-h-48 overflow-auto rounded bg-white/70 p-2 text-xs">{JSON.stringify(part.output, null, 2)}</pre>
        </details>
      ) : null}
      {part.state === "output-error" ? <p className="mt-2 text-xs text-destructive">{part.errorText}</p> : null}
    </div>
  );
}

function StreamingIndicator() {
  return (
    <div className="flex items-center gap-2 text-sm text-muted-foreground">
      <Loader2 className="animate-spin" size={16} />
      Assistant is thinking...
    </div>
  );
}

const toolLabels = {
  semanticSearchBooks: "Semantic search",
  recommendBooks: "Recommendations",
  generateReadingPlan: "Reading plan",
  suggestTags: "Tag suggestions",
  summarizeBook: "Book summary",
  findBookByISBN: "ISBN enrichment",
};
