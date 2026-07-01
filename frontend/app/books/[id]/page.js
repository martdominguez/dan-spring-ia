import Link from "next/link";
import { Edit } from "lucide-react";
import { PageHeader } from "@/components/common/page-header";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { catalogApi } from "@/lib/catalog-api";
import { formatDate, toArray } from "@/lib/utils";

export const dynamic = "force-dynamic";

export default async function BookDetailsPage({ params }) {
  const { id } = await params;
  const book = await catalogApi.getBook(id);
  return (
    <>
      <PageHeader title={book.title} description={book.subtitle} actions={<Button asChild><Link href={`/books/${book.id}/edit`}><Edit size={16} /> Edit</Link></Button>} />
      <div className="grid gap-4 lg:grid-cols-[2fr_1fr]">
        <Card>
          <CardHeader><CardTitle>Details</CardTitle></CardHeader>
          <CardContent className="grid gap-3 text-sm">
            <p>{book.description || "No description yet."}</p>
            <dl className="grid gap-2 sm:grid-cols-2">
              <Info label="ISBN-10" value={book.isbn10} />
              <Info label="ISBN-13" value={book.isbn13} />
              <Info label="Publication" value={formatDate(book.publicationDate)} />
              <Info label="Pages" value={book.pageCount} />
              <Info label="Language" value={book.language} />
              <Info label="Edition" value={book.edition} />
            </dl>
          </CardContent>
        </Card>
        <Card>
          <CardHeader><CardTitle>Library state</CardTitle></CardHeader>
          <CardContent className="grid gap-3 text-sm">
            <Info label="Publisher" value={book.publisher?.name} />
            <Info label="Reading status" value={book.readingStatus} />
            <Info label="Rating" value={book.personalRating ? `${book.personalRating}/5` : null} />
            <Info label="Favorite" value={book.favorite ? "Yes" : "No"} />
            <Info label="Authors" value={toArray(book.authors).map((a) => `${a.firstName} ${a.lastName}`).join(", ")} />
            <Info label="Categories" value={toArray(book.categories).map((c) => c.name).join(", ")} />
            <Info label="Tags" value={toArray(book.tags).map((t) => t.name).join(", ")} />
          </CardContent>
        </Card>
      </div>
    </>
  );
}

function Info({ label, value }) {
  return (
    <div>
      <dt className="text-xs uppercase text-muted-foreground">{label}</dt>
      <dd className="font-medium">{value || "Not set"}</dd>
    </div>
  );
}
