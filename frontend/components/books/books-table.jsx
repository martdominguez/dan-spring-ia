import Link from "next/link";
import { Edit, Eye, Plus } from "lucide-react";
import { deleteBookAction } from "@/app/actions/catalog-actions";
import { DeleteButton } from "@/components/common/delete-button";
import { Pagination } from "@/components/common/pagination";
import { PageHeader } from "@/components/common/page-header";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";

export function BooksTable({ page, searchParams }) {
  const books = page.content || [];
  return (
    <>
      <PageHeader
        title="Books"
        description="Search, sort, and maintain the library collection."
        actions={<Button asChild><Link href="/books/new"><Plus size={16} /> New book</Link></Button>}
      />
      <form className="grid gap-3 rounded-lg border border-border bg-card p-4 sm:grid-cols-[1fr_180px_120px]">
        <input name="query" defaultValue={searchParams.query || ""} placeholder="Filter by title" className="h-10 rounded-md border border-border px-3 text-sm" />
        <select name="sort" defaultValue={searchParams.sort || "title,asc"} className="h-10 rounded-md border border-border px-3 text-sm">
          <option value="title,asc">Title A-Z</option>
          <option value="title,desc">Title Z-A</option>
          <option value="createdAt,desc">Newest</option>
          <option value="personalRating,desc">Top rated</option>
        </select>
        <Button type="submit" variant="secondary">Filter</Button>
      </form>
      <Card>
        <CardContent className="overflow-x-auto p-0">
          <table className="w-full min-w-[760px] text-left text-sm">
            <thead className="border-b border-border bg-muted text-xs uppercase text-muted-foreground">
              <tr>
                <th className="px-4 py-3">Title</th>
                <th className="px-4 py-3">Publisher</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3">Rating</th>
                <th className="px-4 py-3 text-right">Actions</th>
              </tr>
            </thead>
            <tbody>
              {books.map((book) => (
                <tr key={book.id} className="border-b border-border last:border-0">
                  <td className="px-4 py-3 font-medium">{book.title}</td>
                  <td className="px-4 py-3 text-muted-foreground">{book.publisher?.name || "Not set"}</td>
                  <td className="px-4 py-3">{book.readingStatus || "Not set"}</td>
                  <td className="px-4 py-3">{book.personalRating ? `${book.personalRating}/5` : "Not rated"}</td>
                  <td className="px-4 py-3">
                    <div className="flex justify-end gap-2">
                      <Button asChild variant="ghost" size="icon"><Link href={`/books/${book.id}`} aria-label="View book"><Eye size={16} /></Link></Button>
                      <Button asChild variant="ghost" size="icon"><Link href={`/books/${book.id}/edit`} aria-label="Edit book"><Edit size={16} /></Link></Button>
                      <DeleteButton id={book.id} action={deleteBookAction} label="Delete book" />
                    </div>
                  </td>
                </tr>
              ))}
              {!books.length ? (
                <tr><td colSpan="5" className="px-4 py-10 text-center text-muted-foreground">No books found.</td></tr>
              ) : null}
            </tbody>
          </table>
        </CardContent>
      </Card>
      <Pagination page={page} searchParams={searchParams} />
    </>
  );
}
