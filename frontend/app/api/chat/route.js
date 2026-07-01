import { openai } from "@ai-sdk/openai";
import {
  convertToModelMessages,
  createUIMessageStreamResponse,
  isStepCount,
  streamText,
  toUIMessageStream,
} from "ai";
import { chatTools } from "@/lib/ai/chat-tools";

export const maxDuration = 30;

const system = `
You are the Book Library conversational assistant.

Architecture boundaries:
- Traditional CRUD belongs to book-catalog-service and is handled by the normal UI.
- You must never claim to query a database or catalog directly.
- When you need catalog intelligence, call the provided tools. Those tools call book-intelligence-service.
- book-intelligence-service uses Spring AI and its configured integrations as the backend source for AI operations.
- You may summarize tool results, explain tradeoffs, and ask follow-up questions.
- You must not save, update, or delete catalog records.
- If a user wants to create or edit a book, guide them to the Books or Import screens.

Be concise, practical, and clear when tool results are incomplete.
`;

export async function POST(req) {
  const { messages } = await req.json();

  const result = streamText({
    model: openai(process.env.AI_ASSISTANT_MODEL || "gpt-4.1-mini"),
    system,
    messages: await convertToModelMessages(messages),
    tools: chatTools,
    stopWhen: isStepCount(6),
  });

  return createUIMessageStreamResponse({
    stream: toUIMessageStream({
      stream: result.stream,
      originalMessages: messages,
    }),
  });
}
