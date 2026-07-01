import { BooksTable } from "@/components/books/books-table";
import { catalogApi, pageParams } from "@/lib/catalog-api";

export const dynamic = "force-dynamic";

export default async function BooksPage({ searchParams }) {
  const params = await searchParams;
  // Server Component read: table HTML is rendered with data from the REST API.
  const page = await catalogApi.listBooks({ ...pageParams(params, { sort: "title,asc" }), query: params.query });
  return <BooksTable page={page} searchParams={params} />;
}
