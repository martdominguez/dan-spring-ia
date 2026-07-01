"use client";

import { zodResolver } from "@hookform/resolvers/zod";
import { Edit, Plus } from "lucide-react";
import { useState, useTransition } from "react";
import { useForm } from "react-hook-form";
import { DeleteButton } from "@/components/common/delete-button";
import { Pagination } from "@/components/common/pagination";
import { PageHeader } from "@/components/common/page-header";
import { TextField } from "@/components/common/form-field";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";

export function EntityManager({ title, description, page, searchParams, fields, schema, saveAction, deleteAction, displayName }) {
  const [editing, setEditing] = useState(null);
  const [pending, startTransition] = useTransition();
  const defaults = Object.fromEntries(fields.map((field) => [field.name, ""]));
  const form = useForm({ resolver: zodResolver(schema), defaultValues: defaults });

  function beginEdit(item) {
    setEditing(item);
    form.reset({ ...defaults, ...item });
  }

  function clear() {
    setEditing(null);
    form.reset(defaults);
  }

  function onSubmit(values) {
    startTransition(async () => {
      const result = await saveAction({ ...values, id: editing?.id });
      if (result.ok) clear();
      if (result.fieldErrors) {
        Object.entries(result.fieldErrors).forEach(([name, messages]) => form.setError(name, { message: messages[0] }));
      }
      if (result.message && !result.ok) form.setError("root", { message: result.message });
    });
  }

  const records = filterRecords(page.content || [], searchParams.filter);

  return (
    <>
      <PageHeader title={title} description={description} />
      <div className="grid gap-4 lg:grid-cols-[360px_1fr]">
        <Card>
          <CardContent className="p-5">
            <form onSubmit={form.handleSubmit(onSubmit)} className="grid gap-4">
              <div className="flex items-center justify-between">
                <h2 className="font-semibold">{editing ? "Edit record" : "Create record"}</h2>
                {editing ? <Button type="button" variant="ghost" size="sm" onClick={clear}>Cancel</Button> : null}
              </div>
              {form.formState.errors.root ? <p className="text-sm text-destructive">{form.formState.errors.root.message}</p> : null}
              {fields.map((field) => (
                <TextField
                  key={field.name}
                  label={field.label}
                  type={field.type === "date" ? "date" : undefined}
                  textarea={field.type === "textarea"}
                  register={form.register(field.name)}
                  error={form.formState.errors[field.name]}
                />
              ))}
              <Button disabled={pending}><Plus size={16} /> {pending ? "Saving..." : editing ? "Save changes" : `Add ${displayName}`}</Button>
            </form>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="grid gap-4 p-5">
            <form className="grid gap-3 sm:grid-cols-[1fr_160px_110px]">
              <input name="filter" defaultValue={searchParams.filter || ""} placeholder="Filter current page" className="h-10 rounded-md border border-border px-3 text-sm" />
              <select name="sort" defaultValue={searchParams.sort || "name,asc"} className="h-10 rounded-md border border-border px-3 text-sm">
                <option value="name,asc">Name A-Z</option>
                <option value="name,desc">Name Z-A</option>
                <option value="id,desc">Newest</option>
              </select>
              <Button type="submit" variant="secondary">Apply</Button>
            </form>
            <div className="overflow-x-auto">
              <table className="w-full min-w-[520px] text-left text-sm">
                <thead className="border-b border-border bg-muted text-xs uppercase text-muted-foreground">
                  <tr><th className="px-3 py-3">Name</th><th className="px-3 py-3">Details</th><th className="px-3 py-3 text-right">Actions</th></tr>
                </thead>
                <tbody>
                  {records.map((item) => (
                    <tr key={item.id} className="border-b border-border last:border-0">
                      <td className="px-3 py-3 font-medium">{displayNameFor(item)}</td>
                      <td className="px-3 py-3 text-muted-foreground">{secondaryFor(item)}</td>
                      <td className="px-3 py-3">
                        <div className="flex justify-end gap-2">
                          <Button type="button" variant="ghost" size="icon" onClick={() => beginEdit(item)} aria-label="Edit"><Edit size={16} /></Button>
                          <DeleteButton id={item.id} action={deleteAction} label="Delete" />
                        </div>
                      </td>
                    </tr>
                  ))}
                  {!records.length ? <tr><td colSpan="3" className="px-3 py-8 text-center text-muted-foreground">No records found.</td></tr> : null}
                </tbody>
              </table>
            </div>
            <Pagination page={page} searchParams={searchParams} />
          </CardContent>
        </Card>
      </div>
    </>
  );
}

function displayNameFor(item) {
  if (item.firstName || item.lastName) return `${item.firstName || ""} ${item.lastName || ""}`.trim();
  return item.name;
}

function secondaryFor(item) {
  return item.biography || item.description || item.website || item.country || item.nationality || "No details";
}

function filterRecords(records, filter) {
  if (!filter) return records;
  const term = filter.toLowerCase();
  return records.filter((item) => `${displayNameFor(item)} ${secondaryFor(item)}`.toLowerCase().includes(term));
}
