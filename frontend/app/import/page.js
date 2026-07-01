import { PageHeader } from "@/components/common/page-header";
import { ImportWizard } from "@/components/import/import-wizard";
import { catalogApi } from "@/lib/catalog-api";

export const dynamic = "force-dynamic";

export default async function ImportPage() {
  const [authors, publishers, categories, tags] = await Promise.all([
    catalogApi.listAuthors({ page: 0, size: 200, sort: "lastName,asc" }),
    catalogApi.listPublishers({ page: 0, size: 200, sort: "name,asc" }),
    catalogApi.listCategories({ page: 0, size: 200, sort: "name,asc" }),
    catalogApi.listTags({ page: 0, size: 200, sort: "name,asc" }),
  ]);

  return (
    <>
      <PageHeader title="Import" description="Extract and enrich PDF or EPUB metadata before saving a book." />
      <ImportWizard authors={authors.content || []} publishers={publishers.content || []} categories={categories.content || []} tags={tags.content || []} />
    </>
  );
}
