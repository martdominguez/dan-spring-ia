import { z } from "zod";

const optionalText = z.string().trim().optional().or(z.literal(""));
const optionalUrl = z.string().trim().url("Enter a valid URL").optional().or(z.literal(""));
const optionalDate = z.string().optional().or(z.literal(""));
const idArray = z.array(z.coerce.number()).default([]);

export const authorSchema = z.object({
  firstName: z.string().trim().min(1, "First name is required"),
  lastName: z.string().trim().min(1, "Last name is required"),
  biography: optionalText,
  birthDate: optionalDate,
  deathDate: optionalDate,
  nationality: optionalText,
}).refine((data) => !data.birthDate || !data.deathDate || data.deathDate > data.birthDate, {
  message: "Death date must be after birth date",
  path: ["deathDate"],
});

export const publisherSchema = z.object({
  name: z.string().trim().min(1, "Publisher name is required"),
  website: optionalUrl,
  country: optionalText,
});

export const categorySchema = z.object({
  name: z.string().trim().min(1, "Category name is required"),
  description: optionalText,
});

export const tagSchema = z.object({
  name: z.string().trim().min(1, "Tag name is required"),
});

export const bookSchema = z.object({
  isbn10: z.string().trim().length(10, "ISBN-10 must contain exactly 10 characters").optional().or(z.literal("")),
  isbn13: z.string().trim().length(13, "ISBN-13 must contain exactly 13 characters").optional().or(z.literal("")),
  title: z.string().trim().min(1, "Title is required"),
  subtitle: optionalText,
  description: optionalText,
  publicationDate: optionalDate,
  edition: optionalText,
  language: optionalText,
  pageCount: z.coerce.number().positive("Page count must be positive").optional().or(z.literal("")),
  publisherId: z.coerce.number().optional().or(z.literal("")),
  authorIds: idArray,
  categoryIds: idArray,
  tagIds: idArray,
  personalRating: z.coerce.number().min(1).max(5).optional().or(z.literal("")),
  readingStatus: optionalText,
  purchaseDate: optionalDate,
  purchasePrice: z.coerce.number().positive("Purchase price must be positive").optional().or(z.literal("")),
  purchaseLocation: optionalText,
  notes: optionalText,
  ebook: z.coerce.boolean().default(false),
  physicalBook: z.coerce.boolean().default(false),
  favorite: z.coerce.boolean().default(false),
}).refine((data) => !data.publicationDate || data.publicationDate <= new Date().toISOString().slice(0, 10), {
  message: "Publication date cannot be in the future",
  path: ["publicationDate"],
}).refine((data) => !data.purchaseDate || data.purchaseDate <= new Date().toISOString().slice(0, 10), {
  message: "Purchase date cannot be in the future",
  path: ["purchaseDate"],
});

export function cleanPayload(values) {
  return Object.fromEntries(
    Object.entries(values).map(([key, value]) => {
      if (value === "") return [key, null];
      if (Array.isArray(value)) return [key, value.map(Number)];
      return [key, value];
    })
  );
}
