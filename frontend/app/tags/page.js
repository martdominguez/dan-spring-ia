import { deleteTagAction, saveTagAction } from "@/app/actions/catalog-actions";
import { EntityManager } from "@/components/entities/entity-manager";
import { catalogApi, pageParams } from "@/lib/catalog-api";
import { tagSchema } from "@/lib/schemas";

export const dynamic = "force-dynamic";

export default async function TagsPage({ searchParams }) {
  const params = await searchParams;
  const page = await catalogApi.listTags(pageParams(params, { sort: params.sort || "name,asc" }));
  return <EntityManager title="Tags" description="Maintain lightweight labels for flexible filtering." page={page} searchParams={params} schema={tagSchema} saveAction={saveTagAction} deleteAction={deleteTagAction} displayName="tag" fields={[
    { name: "name", label: "Name" },
  ]} />;
}
