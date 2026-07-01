import { notFound } from "next/navigation";

const DEFAULT_BASE_URL = "http://localhost:8080";

export class CatalogApiError extends Error {
  constructor(message, { status, details } = {}) {
    super(message);
    this.name = "CatalogApiError";
    this.status = status;
    this.details = details;
  }
}

export function catalogBaseUrl() {
  return process.env.NEXT_PUBLIC_CATALOG_API || DEFAULT_BASE_URL;
}

function buildUrl(path, params = {}) {
  const url = new URL(path, catalogBaseUrl());
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== "") {
      url.searchParams.set(key, value);
    }
  });
  return url;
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

export async function catalogFetch(path, { method = "GET", body, params, cache = "no-store" } = {}) {
  const response = await fetch(buildUrl(path, params), {
    method,
    cache,
    headers: body ? { "Content-Type": "application/json" } : undefined,
    body: body ? JSON.stringify(body) : undefined,
  }).catch((error) => {
    throw new CatalogApiError("Catalog service is unavailable", { details: error.message });
  });

  const payload = await parseResponse(response);
  if (response.status === 404) notFound();
  if (!response.ok) {
    throw new CatalogApiError(payload?.message || "Catalog request failed", {
      status: response.status,
      details: payload,
    });
  }
  return payload;
}

export function pageParams(searchParams = {}, defaults = {}) {
  return {
    page: searchParams.page || defaults.page || 0,
    size: searchParams.size || defaults.size || 10,
    sort: searchParams.sort || defaults.sort || "name,asc",
  };
}

export const catalogApi = {
  dashboard: async () => {
    const [books, authors, publishers, categories, tags] = await Promise.all([
      catalogFetch("/api/books", { params: { page: 0, size: 1 } }),
      catalogFetch("/api/authors", { params: { page: 0, size: 1 } }),
      catalogFetch("/api/publishers", { params: { page: 0, size: 1 } }),
      catalogFetch("/api/categories", { params: { page: 0, size: 1 } }),
      catalogFetch("/api/tags", { params: { page: 0, size: 1 } }),
    ]);
    return { books, authors, publishers, categories, tags };
  },
  listBooks: (params) => catalogFetch(params?.query ? "/api/books/search" : "/api/books", {
    params: { ...params, title: params?.query, query: undefined },
  }),
  getBook: (id) => catalogFetch(`/api/books/${id}`),
  createBook: (body) => catalogFetch("/api/books", { method: "POST", body }),
  updateBook: (id, body) => catalogFetch(`/api/books/${id}`, { method: "PUT", body }),
  deleteBook: (id) => catalogFetch(`/api/books/${id}`, { method: "DELETE" }),
  listAuthors: (params) => catalogFetch("/api/authors", { params }),
  createAuthor: (body) => catalogFetch("/api/authors", { method: "POST", body }),
  updateAuthor: (id, body) => catalogFetch(`/api/authors/${id}`, { method: "PUT", body }),
  deleteAuthor: (id) => catalogFetch(`/api/authors/${id}`, { method: "DELETE" }),
  listPublishers: (params) => catalogFetch("/api/publishers", { params }),
  createPublisher: (body) => catalogFetch("/api/publishers", { method: "POST", body }),
  updatePublisher: (id, body) => catalogFetch(`/api/publishers/${id}`, { method: "PUT", body }),
  deletePublisher: (id) => catalogFetch(`/api/publishers/${id}`, { method: "DELETE" }),
  listCategories: (params) => catalogFetch("/api/categories", { params }),
  createCategory: (body) => catalogFetch("/api/categories", { method: "POST", body }),
  updateCategory: (id, body) => catalogFetch(`/api/categories/${id}`, { method: "PUT", body }),
  deleteCategory: (id) => catalogFetch(`/api/categories/${id}`, { method: "DELETE" }),
  listTags: (params) => catalogFetch("/api/tags", { params }),
  createTag: (body) => catalogFetch("/api/tags", { method: "POST", body }),
  updateTag: (id, body) => catalogFetch(`/api/tags/${id}`, { method: "PUT", body }),
  deleteTag: (id) => catalogFetch(`/api/tags/${id}`, { method: "DELETE" }),
};
