"use server";

import { revalidatePath } from "next/cache";
import { redirect } from "next/navigation";
import { catalogApi, CatalogApiError } from "@/lib/catalog-api";
import { authorSchema, bookSchema, categorySchema, cleanPayload, publisherSchema, tagSchema } from "@/lib/schemas";

function actionError(error) {
  if (error instanceof CatalogApiError) {
    return { ok: false, message: error.message, details: error.details };
  }
  return { ok: false, message: "Unexpected error while saving data" };
}

async function mutate(schema, values, operation, paths = []) {
  const parsed = schema.safeParse(values);
  if (!parsed.success) {
    return { ok: false, message: "Please fix the validation errors", fieldErrors: parsed.error.flatten().fieldErrors };
  }
  try {
    const result = await operation(cleanPayload(parsed.data));
    paths.forEach((path) => revalidatePath(path));
    return { ok: true, data: result };
  } catch (error) {
    return actionError(error);
  }
}

// Server Actions are used for mutations so validation, REST writes, and cache
// invalidation stay on the server side while form components stay focused on UI.
export async function saveBookAction(values) {
  const result = await mutate(bookSchema, values, (payload) => (
    values.id ? catalogApi.updateBook(values.id, payload) : catalogApi.createBook(payload)
  ), ["/books", "/dashboard"]);
  if (result.ok) redirect(`/books/${result.data.id}`);
  return result;
}

export async function deleteBookAction(id) {
  try {
    await catalogApi.deleteBook(id);
    revalidatePath("/books");
    revalidatePath("/dashboard");
    return { ok: true };
  } catch (error) {
    return actionError(error);
  }
}

export async function saveAuthorAction(values) {
  return mutate(authorSchema, values, (payload) => (
    values.id ? catalogApi.updateAuthor(values.id, payload) : catalogApi.createAuthor(payload)
  ), ["/authors", "/books", "/dashboard"]);
}

export async function deleteAuthorAction(id) {
  try {
    await catalogApi.deleteAuthor(id);
    revalidatePath("/authors");
    return { ok: true };
  } catch (error) {
    return actionError(error);
  }
}

export async function savePublisherAction(values) {
  return mutate(publisherSchema, values, (payload) => (
    values.id ? catalogApi.updatePublisher(values.id, payload) : catalogApi.createPublisher(payload)
  ), ["/publishers", "/books", "/dashboard"]);
}

export async function deletePublisherAction(id) {
  try {
    await catalogApi.deletePublisher(id);
    revalidatePath("/publishers");
    return { ok: true };
  } catch (error) {
    return actionError(error);
  }
}

export async function saveCategoryAction(values) {
  return mutate(categorySchema, values, (payload) => (
    values.id ? catalogApi.updateCategory(values.id, payload) : catalogApi.createCategory(payload)
  ), ["/categories", "/books", "/dashboard"]);
}

export async function deleteCategoryAction(id) {
  try {
    await catalogApi.deleteCategory(id);
    revalidatePath("/categories");
    return { ok: true };
  } catch (error) {
    return actionError(error);
  }
}

export async function saveTagAction(values) {
  return mutate(tagSchema, values, (payload) => (
    values.id ? catalogApi.updateTag(values.id, payload) : catalogApi.createTag(payload)
  ), ["/tags", "/books", "/dashboard"]);
}

export async function deleteTagAction(id) {
  try {
    await catalogApi.deleteTag(id);
    revalidatePath("/tags");
    return { ok: true };
  } catch (error) {
    return actionError(error);
  }
}
