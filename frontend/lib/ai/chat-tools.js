import { tool } from "ai";
import { z } from "zod";
import { intelligenceApi } from "@/lib/intelligence-api";

const textList = z.array(z.string()).default([]);

export const chatTools = {
  semanticSearchBooks: tool({
    description: "Search the existing catalog semantically by topic, goal, author, technology, or reading intent.",
    inputSchema: z.object({
      query: z.string().min(1).describe("The user's search query or learning goal."),
    }),
    execute: async ({ query }) => intelligenceApi.semanticSearch(query),
  }),
  recommendBooks: tool({
    description: "Recommend catalog books for a user's prompt, such as what to read next or what to learn.",
    inputSchema: z.object({
      prompt: z.string().min(1).describe("The user's recommendation request."),
    }),
    execute: async ({ prompt }) => intelligenceApi.recommendations(prompt),
  }),
  generateReadingPlan: tool({
    description: "Generate a reading plan from catalog books for a learning goal.",
    inputSchema: z.object({
      learningGoal: z.string().min(1),
      availableTime: z.string().optional().describe("Available time, for example '4 weeks' or '30 minutes per day'."),
      currentKnowledgeLevel: z.string().optional().describe("Current knowledge level, such as beginner, intermediate, or advanced."),
      preferredCategories: textList.describe("Optional category names preferred by the user."),
    }),
    execute: async ({ learningGoal, availableTime, currentKnowledgeLevel, preferredCategories }) => (
      intelligenceApi.readingPlan({
        learningGoal,
        availableTime: availableTime || null,
        currentKnowledgeLevel: currentKnowledgeLevel || null,
        preferredCategories,
      })
    ),
  }),
  suggestTags: tool({
    description: "Suggest normalized tags for book metadata. Use only when the user provides enough book context.",
    inputSchema: z.object({
      title: z.string().min(1),
      description: z.string().optional(),
      authors: textList,
      categories: textList,
      extractedText: z.string().optional(),
    }),
    execute: async (input) => intelligenceApi.suggestTags(input),
  }),
  summarizeBook: tool({
    description: "Generate a short summary, topics, difficulty level, and audience from book metadata supplied by the user.",
    inputSchema: z.object({
      title: z.string().min(1),
      description: z.string().optional(),
      extractedText: z.string().optional(),
      notes: z.string().optional(),
    }),
    execute: async (input) => intelligenceApi.generateSummary(input),
  }),
  findBookByISBN: tool({
    description: "Find external/enriched metadata for an ISBN through the intelligence service.",
    inputSchema: z.object({
      isbn: z.string().min(10).describe("ISBN-10 or ISBN-13."),
    }),
    execute: async ({ isbn }) => intelligenceApi.enrichByIsbn(isbn),
  }),
};
