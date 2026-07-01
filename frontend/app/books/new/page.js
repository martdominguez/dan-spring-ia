import { PageHeader } from "@/components/common/page-header";
import { BookForm } from "@/components/forms/book-form";
import { catalogApi } from "@/lib/catalog-api";

export const dynamic = "force-dynamic";

export default async function CreateBookPage() {
  // Reference data is read in a Server Component; the client form receives plain arrays.
  const [authors, publishers, categories, tags] = await Promise.all([
    catalogApi.listAuthors({ page: 0, size: 200, sort: "lastName,asc" }),
    catalogApi.listPublishers({ page: 0, size: 200, sort: "name,asc" }),
    catalogApi.listCategories({ page: 0, size: 200, sort: "name,asc" }),
    catalogApi.listTags({ page: 0, size: 200, sort: "name,asc" }),
  ]);
  return (
    <>
      <PageHeader title="Create book" description="Add a catalog record with relationships and reading metadata." />
      <BookForm authors={authors.content || []} publishers={publishers.content || []} categories={categories.content || []} tags={tags.content || []} />
    </>
  );
}
