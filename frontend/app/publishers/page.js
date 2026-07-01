import { deletePublisherAction, savePublisherAction } from "@/app/actions/catalog-actions";
import { EntityManager } from "@/components/entities/entity-manager";
import { catalogApi, pageParams } from "@/lib/catalog-api";
import { publisherSchema } from "@/lib/schemas";

export const dynamic = "force-dynamic";

export default async function PublishersPage({ searchParams }) {
  const params = await searchParams;
  const page = await catalogApi.listPublishers(pageParams(params, { sort: params.sort || "name,asc" }));
  return <EntityManager title="Publishers" description="Manage publishing houses and websites." page={page} searchParams={params} schema={publisherSchema} saveAction={savePublisherAction} deleteAction={deletePublisherAction} displayName="publisher" fields={[
    { name: "name", label: "Name" },
    { name: "website", label: "Website" },
    { name: "country", label: "Country" },
  ]} />;
}
