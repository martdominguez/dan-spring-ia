"use client";

import { Bot, Check, Search, Sparkles } from "lucide-react";
import { useState, useTransition } from "react";
import { detectDuplicatesAction, enrichByIsbnAction, generateSummaryAction, suggestTagsAction } from "@/app/actions/intelligence-actions";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";

export function BookAiAssist({ form, authors, categories, tags, markAiField }) {
  const [pending, startTransition] = useTransition();
  const [message, setMessage] = useState("");
  const [metadata, setMetadata] = useState(null);
  const [tagSuggestion, setTagSuggestion] = useState(null);
  const [summary, setSummary] = useState(null);
  const [duplicates, setDuplicates] = useState([]);

  const valuesForAi = () => {
    const values = form.getValues();
    return {
      ...values,
      isbn: values.isbn13 || values.isbn10,
      authors: namesByIds(authors, values.authorIds),
      categories: namesByIds(categories, values.categoryIds),
    };
  };

  function run(action, onSuccess) {
    setMessage("");
    startTransition(async () => {
      const result = await action();
      if (!result.ok) {
        setMessage(result.message);
        return;
      }
      onSuccess(result.data, result);
    });
  }

  function acceptMetadata() {
    if (!metadata) return;
    ["title", "subtitle", "description", "publicationDate", "language", "pageCount", "isbn10", "isbn13"].forEach((field) => {
      if (metadata[field]) {
        form.setValue(field, metadata[field], { shouldDirty: true, shouldValidate: true });
        markAiField(field);
      }
    });
  }

  function acceptSummary() {
    if (!summary?.shortSummary) return;
    form.setValue("description", summary.shortSummary, { shouldDirty: true, shouldValidate: true });
    markAiField("description");
  }

  function acceptMatchingTags() {
    if (!tagSuggestion?.suggestedTags?.length) return;
    const existing = new Map(tags.map((tag) => [tag.name.toLowerCase(), tag.id]));
    const matched = tagSuggestion.suggestedTags.map((name) => existing.get(name.toLowerCase())).filter(Boolean);
    if (matched.length) {
      form.setValue("tagIds", Array.from(new Set([...(form.getValues("tagIds") || []), ...matched])), { shouldDirty: true, shouldValidate: true });
      markAiField("tagIds");
    }
  }

  return (
    <Card className="border-amber-200">
      <CardHeader>
        <CardTitle className="flex items-center gap-2"><Bot size={18} /> AI assistance</CardTitle>
      </CardHeader>
      <CardContent className="grid gap-4 text-sm">
        <div className="flex flex-wrap gap-2">
          <Button type="button" variant="outline" size="sm" disabled={pending} onClick={() => run(() => enrichByIsbnAction(form.getValues("isbn13") || form.getValues("isbn10")), setMetadata)}>
            <Search size={16} /> Find metadata by ISBN
          </Button>
          <Button type="button" variant="outline" size="sm" disabled={pending} onClick={() => run(() => suggestTagsAction(valuesForAi()), setTagSuggestion)}>
            <Sparkles size={16} /> Suggest tags
          </Button>
          <Button type="button" variant="outline" size="sm" disabled={pending} onClick={() => run(() => generateSummaryAction(valuesForAi()), setSummary)}>
            <Sparkles size={16} /> Generate summary
          </Button>
          <Button type="button" variant="outline" size="sm" disabled={pending} onClick={() => run(() => detectDuplicatesAction(valuesForAi()), setDuplicates)}>
            <Search size={16} /> Detect duplicates
          </Button>
        </div>
        {message ? <p className="rounded-md bg-red-50 p-3 text-destructive">{message}</p> : null}
        {metadata ? (
          <Suggestion title="Metadata suggestion" action={<Button type="button" size="sm" onClick={acceptMetadata}><Check size={16} /> Accept fields</Button>}>
            <p className="font-medium">{metadata.title || "Untitled"}</p>
            <p className="text-muted-foreground">{metadata.authors?.join(", ") || "No authors"} · {metadata.source}</p>
          </Suggestion>
        ) : null}
        {tagSuggestion ? (
          <Suggestion title="Tag suggestions" action={<Button type="button" size="sm" onClick={acceptMatchingTags}><Check size={16} /> Accept matching tags</Button>}>
            <p>{tagSuggestion.suggestedTags?.join(", ") || "No tags suggested"}</p>
            <p className="text-muted-foreground">{tagSuggestion.explanation}</p>
          </Suggestion>
        ) : null}
        {summary ? (
          <Suggestion title="Generated summary" action={<Button type="button" size="sm" onClick={acceptSummary}><Check size={16} /> Use as description</Button>}>
            <p>{summary.shortSummary}</p>
            <p className="text-muted-foreground">Topics: {summary.keyTopics?.join(", ") || "none"} · {summary.difficultyLevel}</p>
          </Suggestion>
        ) : null}
        {duplicates.length ? (
          <Suggestion title="Possible duplicates">
            {duplicates.map((book) => (
              <p key={book.id} className="border-b border-border py-2 last:border-0">
                <span className="font-medium">{book.title}</span>
                <span className="text-muted-foreground"> · {book.isbn13 || book.isbn10 || "No ISBN"}</span>
              </p>
            ))}
          </Suggestion>
        ) : null}
      </CardContent>
    </Card>
  );
}

function Suggestion({ title, action, children }) {
  return (
    <div className="rounded-md border border-amber-200 bg-amber-50 p-3">
      <div className="mb-2 flex items-center justify-between gap-3">
        <h3 className="font-medium text-amber-900">{title}</h3>
        {action}
      </div>
      <div className="grid gap-1 text-amber-950">{children}</div>
    </div>
  );
}

function namesByIds(items, ids = []) {
  const set = new Set((ids || []).map(String));
  return items
    .filter((item) => set.has(String(item.id)))
    .map((item) => item.name || `${item.firstName} ${item.lastName}`);
}
