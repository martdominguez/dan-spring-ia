const DEFAULT_BASE_URL = "http://localhost:8081";

export class IntelligenceApiError extends Error {
  constructor(message, { status, details } = {}) {
    super(message);
    this.name = "IntelligenceApiError";
    this.status = status;
    this.details = details;
  }
}

export function intelligenceBaseUrl() {
  return process.env.NEXT_PUBLIC_INTELLIGENCE_API || DEFAULT_BASE_URL;
}

function buildUrl(path) {
  return new URL(path, intelligenceBaseUrl());
}

async function parseResponse(response) {
  const text = await response.text();
  if (!text) return null;
  try {
    return JSON.parse(text);
  } catch {
    return text;
  }
}

export async function intelligenceFetch(path, { method = "GET", body, formData } = {}) {
  const response = await fetch(buildUrl(path), {
    method,
    cache: "no-store",
    headers: body ? { "Content-Type": "application/json" } : undefined,
    body: formData || (body ? JSON.stringify(body) : undefined),
  }).catch((error) => {
    throw new IntelligenceApiError("Intelligence service is unavailable", { details: error.message });
  });

  const payload = await parseResponse(response);
  if (!response.ok) {
    throw new IntelligenceApiError(payload?.message || "Intelligence request failed", {
      status: response.status,
      details: payload,
    });
  }
  return payload;
}

export const intelligenceApi = {
  extractMetadata: (formData) => intelligenceFetch("/api/metadata/extract", { method: "POST", formData }),
  suggestMetadata: (body) => intelligenceFetch("/api/metadata/suggest", { method: "POST", body }),
  enrichByIsbn: (isbn) => intelligenceFetch(`/api/enrichment/isbn/${encodeURIComponent(isbn)}`),
  suggestTags: (body) => intelligenceFetch("/api/ai/tags", { method: "POST", body }),
  generateSummary: (body) => intelligenceFetch("/api/ai/summary", { method: "POST", body }),
  semanticSearch: (query) => intelligenceFetch("/api/ai/semantic-search", { method: "POST", body: { query } }),
  recommendations: (prompt) => intelligenceFetch("/api/ai/recommendations", { method: "POST", body: { prompt } }),
  readingPlan: (body) => intelligenceFetch("/api/ai/reading-plan", { method: "POST", body }),
};

export function normalizeBookMetadata(metadata = {}) {
  const isbn10 = metadata.isbn10 || "";
  const isbn13 = metadata.isbn13 || "";
  return {
    isbn10,
    isbn13,
    title: metadata.title || "",
    subtitle: metadata.subtitle || "",
    description: metadata.description || "",
    publicationDate: metadata.publicationDate || "",
    language: metadata.language || "",
    pageCount: metadata.pageCount || "",
    authors: metadata.authors || [],
    publisher: metadata.publisher || "",
    categories: metadata.categories || [],
    source: metadata.source || metadata.format || "intelligence-service",
    confidenceScore: metadata.confidenceScore ?? 0,
    warnings: metadata.warnings || [],
    isbn: isbn13 || isbn10,
  };
}

export function mergeMetadata(base = {}, enrichment = {}) {
  return {
    ...base,
    ...Object.fromEntries(Object.entries(enrichment).filter(([, value]) => value !== null && value !== undefined && value !== "")),
    authors: enrichment.authors?.length ? enrichment.authors : base.authors || [],
    categories: enrichment.categories?.length ? enrichment.categories : base.categories || [],
    warnings: [...(base.warnings || []), ...(enrichment.warnings || [])],
  };
}
