"use client";

import { Check, FileUp, RefreshCw, Save, WandSparkles } from "lucide-react";
import { useMemo, useState, useTransition } from "react";
import { saveBookAction } from "@/app/actions/catalog-actions";
import { extractMetadataAction, mergeEnrichmentAction } from "@/app/actions/intelligence-actions";
import { FieldStateBadge } from "@/components/ai/ai-field-state";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";

const emptyMetadata = {
  isbn10: "",
  isbn13: "",
  title: "",
  subtitle: "",
  description: "",
  publicationDate: "",
  language: "",
  pageCount: "",
  authors: [],
  publisher: "",
  categories: [],
  warnings: [],
};

export function ImportWizard({ authors, publishers, categories, tags }) {
  const [pending, startTransition] = useTransition();
  const [step, setStep] = useState("upload");
  const [message, setMessage] = useState("");
  const [metadata, setMetadata] = useState(emptyMetadata);
  const [fieldSources, setFieldSources] = useState({});
  const [selected, setSelected] = useState({ authorIds: [], publisherId: "", categoryIds: [], tagIds: [] });

  const isbn = metadata.isbn13 || metadata.isbn10;
  const catalogPayload = useMemo(() => ({
    isbn10: metadata.isbn10 || "",
    isbn13: metadata.isbn13 || "",
    title: metadata.title || "",
    subtitle: metadata.subtitle || "",
    description: metadata.description || "",
    publicationDate: normalizeDate(metadata.publicationDate),
    language: metadata.language || "",
    pageCount: metadata.pageCount || "",
    publisherId: selected.publisherId || "",
    authorIds: selected.authorIds,
    categoryIds: selected.categoryIds,
    tagIds: selected.tagIds,
    ebook: true,
    physicalBook: false,
    favorite: false,
  }), [metadata, selected]);

  function onExtract(event) {
    event.preventDefault();
    const file = event.currentTarget.file.files[0];
    if (!file) {
      setMessage("Choose a PDF or EPUB file first.");
      return;
    }
    setMessage("");
    const formData = new FormData();
    formData.append("file", file);
    startTransition(async () => {
      const result = await extractMetadataAction(formData);
      if (!result.ok) {
        setMessage(result.message);
        return;
      }
      setMetadata({ ...emptyMetadata, ...result.data });
      setFieldSources(Object.fromEntries(Object.keys(result.data).map((key) => [key, "ai"])));
      setStep("review");
    });
  }

  function updateField(name, value) {
    setMetadata((current) => ({ ...current, [name]: value }));
    setFieldSources((current) => ({ ...current, [name]: "edited" }));
  }

  function enrich() {
    if (!isbn) {
      setMessage("An ISBN is required before enrichment.");
      return;
    }
    setMessage("");
    startTransition(async () => {
      const result = await mergeEnrichmentAction(metadata);
      if (!result.ok) {
        setMessage(result.message);
        return;
      }
      setMetadata(result.data);
      setFieldSources((current) => ({
        ...current,
        ...Object.fromEntries(Object.keys(result.enrichment || {}).map((key) => [key, current[key] === "edited" ? "edited" : "ai"])),
      }));
      setStep("confirm");
    });
  }

  function save() {
    setMessage("");
    startTransition(async () => {
      const result = await saveBookAction(catalogPayload);
      if (result?.message) setMessage(result.message);
    });
  }

  return (
    <div className="grid gap-4 xl:grid-cols-[1fr_360px]">
      <Card>
        <CardHeader><CardTitle>Import workflow</CardTitle></CardHeader>
        <CardContent className="grid gap-5">
          <StepIndicator step={step} />
          {message ? <p className="rounded-md bg-red-50 p-3 text-sm text-destructive">{message}</p> : null}
          <form onSubmit={onExtract} className="grid gap-3 rounded-md border border-border p-4">
            <label className="grid gap-2 text-sm font-medium">
              Upload PDF or EPUB
              <input name="file" type="file" accept=".pdf,.epub,application/pdf,application/epub+zip" className="rounded-md border border-border bg-card p-2 text-sm" />
            </label>
            <Button disabled={pending} className="w-fit"><FileUp size={16} /> Extract metadata</Button>
          </form>
          {step !== "upload" ? (
            <>
              <div className="grid gap-4 md:grid-cols-2">
                <ImportField label="Title" source={fieldSources.title} value={metadata.title} onChange={(value) => updateField("title", value)} />
                <ImportField label="Subtitle" source={fieldSources.subtitle} value={metadata.subtitle} onChange={(value) => updateField("subtitle", value)} />
                <ImportField label="ISBN-10" source={fieldSources.isbn10} value={metadata.isbn10} onChange={(value) => updateField("isbn10", value)} />
                <ImportField label="ISBN-13" source={fieldSources.isbn13} value={metadata.isbn13} onChange={(value) => updateField("isbn13", value)} />
                <ImportField label="Language" source={fieldSources.language} value={metadata.language} onChange={(value) => updateField("language", value)} />
                <ImportField label="Page count" type="number" source={fieldSources.pageCount} value={metadata.pageCount} onChange={(value) => updateField("pageCount", value)} />
                <ImportField label="Publication date" type="date" source={fieldSources.publicationDate} value={normalizeDate(metadata.publicationDate)} onChange={(value) => updateField("publicationDate", value)} />
                <ImportField label="Publisher text" source={fieldSources.publisher} value={metadata.publisher} onChange={(value) => updateField("publisher", value)} />
              </div>
              <ImportTextarea label="Description" source={fieldSources.description} value={metadata.description} onChange={(value) => updateField("description", value)} />
              <div className="grid gap-4 md:grid-cols-2">
                <StringList label="Extracted authors" source={fieldSources.authors} values={metadata.authors} onChange={(values) => updateField("authors", values)} />
                <StringList label="Extracted categories" source={fieldSources.categories} values={metadata.categories} onChange={(values) => updateField("categories", values)} />
              </div>
              <div className="flex flex-wrap gap-2">
                <Button type="button" variant="outline" disabled={pending || !isbn} onClick={enrich}><WandSparkles size={16} /> Enrich by ISBN</Button>
                <Button type="button" disabled={pending || !metadata.title} onClick={() => setStep("confirm")}><Check size={16} /> Continue to confirmation</Button>
              </div>
            </>
          ) : null}
        </CardContent>
      </Card>
      <Card>
        <CardHeader><CardTitle>Confirm catalog save</CardTitle></CardHeader>
        <CardContent className="grid gap-4 text-sm">
          <p className="text-muted-foreground">AI extracts and enriches metadata, but only this confirmation writes to the catalog service.</p>
          <SelectMany label="Authors" items={authors} value={selected.authorIds} onChange={(value) => setSelected((current) => ({ ...current, authorIds: value }))} />
          <SelectOne label="Publisher" items={publishers} value={selected.publisherId} onChange={(value) => setSelected((current) => ({ ...current, publisherId: value }))} />
          <SelectMany label="Categories" items={categories} value={selected.categoryIds} onChange={(value) => setSelected((current) => ({ ...current, categoryIds: value }))} />
          <SelectMany label="Tags" items={tags} value={selected.tagIds} onChange={(value) => setSelected((current) => ({ ...current, tagIds: value }))} />
          {metadata.warnings?.length ? (
            <div className="rounded-md border border-amber-200 bg-amber-50 p-3 text-amber-900">
              {metadata.warnings.map((warning) => <p key={warning}>{warning}</p>)}
            </div>
          ) : null}
          <Button disabled={pending || step === "upload" || !metadata.title} onClick={save}><Save size={16} /> Save book to catalog</Button>
        </CardContent>
      </Card>
    </div>
  );
}

function StepIndicator({ step }) {
  const steps = [["upload", "Upload"], ["review", "Review"], ["confirm", "Confirm"]];
  return (
    <div className="flex flex-wrap gap-2">
      {steps.map(([key, label]) => (
        <span key={key} className={`rounded-md border px-3 py-1 text-xs font-medium ${step === key ? "border-primary bg-[#e9f5f2] text-primary" : "border-border bg-muted text-muted-foreground"}`}>
          {label}
        </span>
      ))}
    </div>
  );
}

function ImportField({ label, source, value, onChange, type = "text" }) {
  return (
    <label className="grid gap-1.5 text-sm font-medium">
      <span className="flex items-center gap-2">{label}<FieldStateBadge state={source} /></span>
      <input type={type} value={value || ""} onChange={(event) => onChange(event.target.value)} className="h-10 rounded-md border border-border px-3 text-sm" />
    </label>
  );
}

function ImportTextarea({ label, source, value, onChange }) {
  return (
    <label className="grid gap-1.5 text-sm font-medium">
      <span className="flex items-center gap-2">{label}<FieldStateBadge state={source} /></span>
      <textarea value={value || ""} onChange={(event) => onChange(event.target.value)} className="min-h-28 rounded-md border border-border px-3 py-2 text-sm" />
    </label>
  );
}

function StringList({ label, source, values, onChange }) {
  return (
    <label className="grid gap-1.5 text-sm font-medium">
      <span className="flex items-center gap-2">{label}<FieldStateBadge state={source} /></span>
      <textarea value={(values || []).join("\n")} onChange={(event) => onChange(event.target.value.split("\n").map((value) => value.trim()).filter(Boolean))} className="min-h-24 rounded-md border border-border px-3 py-2 text-sm" />
    </label>
  );
}

function SelectMany({ label, items, value, onChange }) {
  return (
    <label className="grid gap-1.5 font-medium">
      {label}
      <select multiple value={value.map(String)} onChange={(event) => onChange(Array.from(event.target.selectedOptions).map((option) => Number(option.value)))} className="min-h-28 rounded-md border border-border bg-card p-2">
        {items.map((item) => <option key={item.id} value={item.id}>{item.name || `${item.firstName} ${item.lastName}`}</option>)}
      </select>
    </label>
  );
}

function SelectOne({ label, items, value, onChange }) {
  return (
    <label className="grid gap-1.5 font-medium">
      {label}
      <select value={value} onChange={(event) => onChange(event.target.value)} className="h-10 rounded-md border border-border bg-card px-3">
        <option value="">No publisher</option>
        {items.map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}
      </select>
    </label>
  );
}

function normalizeDate(value) {
  if (!value) return "";
  return String(value).slice(0, 10);
}
