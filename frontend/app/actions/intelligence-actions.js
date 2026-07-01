"use server";

import { intelligenceApi, IntelligenceApiError, mergeMetadata, normalizeBookMetadata } from "@/lib/intelligence-api";

function actionError(error) {
  if (error instanceof IntelligenceApiError) {
    return { ok: false, message: error.message, details: error.details };
  }
  return { ok: false, message: "Unexpected intelligence service error" };
}

export async function extractMetadataAction(formData) {
  try {
    const payload = await intelligenceApi.extractMetadata(formData);
    return { ok: true, data: normalizeBookMetadata(payload) };
  } catch (error) {
    return actionError(error);
  }
}

export async function enrichByIsbnAction(isbn) {
  if (!isbn) return { ok: false, message: "ISBN is required" };
  try {
    const payload = await intelligenceApi.enrichByIsbn(isbn);
    return { ok: true, data: normalizeBookMetadata(payload) };
  } catch (error) {
    return actionError(error);
  }
}

export async function mergeEnrichmentAction(metadata) {
  const isbn = metadata.isbn || metadata.isbn13 || metadata.isbn10;
  if (!isbn) return { ok: false, message: "An ISBN is required before enrichment" };
  try {
    const enriched = normalizeBookMetadata(await intelligenceApi.enrichByIsbn(isbn));
    return { ok: true, data: mergeMetadata(metadata, enriched), enrichment: enriched };
  } catch (error) {
    return actionError(error);
  }
}

export async function suggestTagsAction(values) {
  try {
    const payload = await intelligenceApi.suggestTags({
      title: values.title,
      description: values.description,
      authors: values.authors || [],
      categories: values.categories || [],
      extractedText: values.extractedText || null,
    });
    return { ok: true, data: payload };
  } catch (error) {
    return actionError(error);
  }
}

export async function generateSummaryAction(values) {
  try {
    const payload = await intelligenceApi.generateSummary({
      title: values.title,
      description: values.description,
      extractedText: values.extractedText || null,
      notes: values.notes || null,
    });
    return { ok: true, data: payload };
  } catch (error) {
    return actionError(error);
  }
}

export async function detectDuplicatesAction(values) {
  try {
    const payload = await intelligenceApi.suggestMetadata({
      isbn: values.isbn || values.isbn13 || values.isbn10 || null,
      title: values.title,
      authors: values.authors || [],
      publisher: values.publisher || null,
      description: values.description || null,
      categories: values.categories || [],
    });
    return { ok: true, data: payload.possibleDuplicates || [], metadata: payload };
  } catch (error) {
    return actionError(error);
  }
}

export async function semanticSearchAction(query) {
  try {
    const payload = await intelligenceApi.semanticSearch(query);
    return { ok: true, data: payload };
  } catch (error) {
    return actionError(error);
  }
}

export async function recommendationsAction(prompt) {
  try {
    const payload = await intelligenceApi.recommendations(prompt);
    return { ok: true, data: payload };
  } catch (error) {
    return actionError(error);
  }
}
