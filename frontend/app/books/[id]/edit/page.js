import { PageHeader } from "@/components/common/page-header";
import { BookForm } from "@/components/forms/book-form";
import { catalogApi } from "@/lib/catalog-api";

export const dynamic = "force-dynamic";

export default async function EditBookPage({ params }) {
  const { id } = await params;
  const [book, authors, publishers, categories, tags] = await Promise.all([
    catalogApi.getBook(id),
    catalogApi.listAuthors({ page: 0, size: 200, sort: "lastName,asc" }),
    catalogApi.listPublishers({ page: 0, size: 200, sort: "name,asc" }),
    catalogApi.listCategories({ page: 0, size: 200, sort: "name,asc" }),
    catalogApi.listTags({ page: 0, size: 200, sort: "name,asc" }),
  ]);
  return (
    <>
      <PageHeader title={`Edit ${book.title}`} description="Update catalog metadata through the REST API." />
      <BookForm book={book} authors={authors.content || []} publishers={publishers.content || []} categories={categories.content || []} tags={tags.content || []} />
    </>
  );
}
