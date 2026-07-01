"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { Save } from "lucide-react";
import { useState } from "react";
import { useForm } from "react-hook-form";
import { useTransition } from "react";
import { saveBookAction } from "@/app/actions/catalog-actions";
import { BookAiAssist } from "@/components/ai/book-ai-assist";
import { FieldStateBadge } from "@/components/ai/ai-field-state";
import { Field, SelectField, TextField } from "@/components/common/form-field";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { bookSchema } from "@/lib/schemas";
import { toArray } from "@/lib/utils";

const statuses = ["WANT_TO_READ", "READING", "COMPLETED", "PAUSED", "ABANDONED"];

function ids(items) {
  return toArray(items).map((item) => item.id);
}

export function BookForm({ book, authors, publishers, categories, tags }) {
  const [pending, startTransition] = useTransition();
  const [aiFields, setAiFields] = useState(new Set());
  const form = useForm({
    resolver: zodResolver(bookSchema),
    defaultValues: {
      id: book?.id,
      isbn10: book?.isbn10 || "",
      isbn13: book?.isbn13 || "",
      title: book?.title || "",
      subtitle: book?.subtitle || "",
      description: book?.description || "",
      publicationDate: book?.publicationDate || "",
      edition: book?.edition || "",
      language: book?.language || "",
      pageCount: book?.pageCount || "",
      publisherId: book?.publisher?.id || "",
      authorIds: ids(book?.authors),
      categoryIds: ids(book?.categories),
      tagIds: ids(book?.tags),
      personalRating: book?.personalRating || "",
      readingStatus: book?.readingStatus || "",
      purchaseDate: book?.purchaseDate || "",
      purchasePrice: book?.purchasePrice || "",
      purchaseLocation: book?.purchaseLocation || "",
      notes: book?.notes || "",
      ebook: Boolean(book?.ebook),
      physicalBook: Boolean(book?.physicalBook),
      favorite: Boolean(book?.favorite),
    },
  });

  function onSubmit(values) {
    startTransition(async () => {
      const result = await saveBookAction({ ...values, id: book?.id });
      if (result?.fieldErrors) {
        Object.entries(result.fieldErrors).forEach(([name, messages]) => form.setError(name, { message: messages[0] }));
      }
      if (result?.message) form.setError("root", { message: result.message });
    });
  }

  function markAiField(name) {
    setAiFields((current) => new Set(current).add(name));
  }

  function registerTracked(name) {
    const registration = form.register(name);
    return {
      ...registration,
      onChange: (event) => {
        setAiFields((current) => {
          if (!current.has(name)) return current;
          const next = new Set(current);
          next.delete(name);
          return next;
        });
        return registration.onChange(event);
      },
    };
  }

  function fieldState(name) {
    if (aiFields.has(name)) return "ai";
    if (form.formState.dirtyFields[name]) return "edited";
    if (book && book[name] !== undefined && book[name] !== null && book[name] !== "") return "original";
    return null;
  }

  function label(name, text) {
    return <span className="flex flex-wrap items-center gap-2">{text}<FieldStateBadge state={fieldState(name)} /></span>;
  }

  return (
    <div className="grid gap-4 xl:grid-cols-[1fr_360px]">
      <Card>
        <CardContent className="p-5">
          <form onSubmit={form.handleSubmit(onSubmit)} className="grid gap-5">
          {form.formState.errors.root ? <p className="rounded-md bg-red-50 p-3 text-sm text-destructive">{form.formState.errors.root.message}</p> : null}
          <div className="grid gap-4 md:grid-cols-2">
            <TextField label={label("title", "Title")} register={registerTracked("title")} error={form.formState.errors.title} />
            <TextField label={label("subtitle", "Subtitle")} register={registerTracked("subtitle")} error={form.formState.errors.subtitle} />
            <TextField label={label("isbn10", "ISBN-10")} register={registerTracked("isbn10")} error={form.formState.errors.isbn10} />
            <TextField label={label("isbn13", "ISBN-13")} register={registerTracked("isbn13")} error={form.formState.errors.isbn13} />
            <TextField label={label("publicationDate", "Publication date")} type="date" register={registerTracked("publicationDate")} error={form.formState.errors.publicationDate} />
            <TextField label={label("edition", "Edition")} register={registerTracked("edition")} error={form.formState.errors.edition} />
            <TextField label={label("language", "Language")} register={registerTracked("language")} error={form.formState.errors.language} />
            <TextField label={label("pageCount", "Page count")} type="number" register={registerTracked("pageCount")} error={form.formState.errors.pageCount} />
            <SelectField label={label("publisherId", "Publisher")} register={registerTracked("publisherId")} error={form.formState.errors.publisherId}>
              <option value="">No publisher</option>
              {publishers.map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}
            </SelectField>
            <SelectField label={label("readingStatus", "Reading status")} register={registerTracked("readingStatus")} error={form.formState.errors.readingStatus}>
              <option value="">Not set</option>
              {statuses.map((status) => <option key={status} value={status}>{status}</option>)}
            </SelectField>
            <TextField label={label("personalRating", "Personal rating")} type="number" min="1" max="5" register={registerTracked("personalRating")} error={form.formState.errors.personalRating} />
            <TextField label={label("purchaseDate", "Purchase date")} type="date" register={registerTracked("purchaseDate")} error={form.formState.errors.purchaseDate} />
            <TextField label={label("purchasePrice", "Purchase price")} type="number" step="0.01" register={registerTracked("purchasePrice")} error={form.formState.errors.purchasePrice} />
            <TextField label={label("purchaseLocation", "Purchase location")} register={registerTracked("purchaseLocation")} error={form.formState.errors.purchaseLocation} />
          </div>
          <TextField label={label("description", "Description")} textarea register={registerTracked("description")} error={form.formState.errors.description} />
          <TextField label={label("notes", "Notes")} textarea register={registerTracked("notes")} error={form.formState.errors.notes} />
          <div className="grid gap-4 md:grid-cols-3">
            <MultiSelect label={label("authorIds", "Authors")} name="authorIds" form={form} items={authors} register={registerTracked("authorIds")} />
            <MultiSelect label={label("categoryIds", "Categories")} name="categoryIds" form={form} items={categories} register={registerTracked("categoryIds")} />
            <MultiSelect label={label("tagIds", "Tags")} name="tagIds" form={form} items={tags} register={registerTracked("tagIds")} />
          </div>
          <div className="flex flex-wrap gap-5 text-sm">
            <label className="flex items-center gap-2"><input type="checkbox" {...form.register("ebook")} /> E-book</label>
            <label className="flex items-center gap-2"><input type="checkbox" {...form.register("physicalBook")} /> Physical book</label>
            <label className="flex items-center gap-2"><input type="checkbox" {...form.register("favorite")} /> Favorite</label>
          </div>
          <Button disabled={pending} className="w-fit"><Save size={16} /> {pending ? "Saving..." : "Save book"}</Button>
          </form>
        </CardContent>
      </Card>
      <BookAiAssist form={form} authors={authors} categories={categories} tags={tags} markAiField={markAiField} />
    </div>
  );
}

function MultiSelect({ label, name, form, items, register }) {
  return (
    <Field label={label} error={form.formState.errors[name]}>
      <select multiple className="min-h-36 rounded-md border border-border bg-card p-2 text-sm" {...register}>
        {items.map((item) => (
          <option key={item.id} value={item.id}>{item.name || `${item.firstName} ${item.lastName}`}</option>
        ))}
      </select>
    </Field>
  );
}
