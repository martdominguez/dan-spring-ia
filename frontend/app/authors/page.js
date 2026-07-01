import { deleteAuthorAction, saveAuthorAction } from "@/app/actions/catalog-actions";
import { EntityManager } from "@/components/entities/entity-manager";
import { catalogApi, pageParams } from "@/lib/catalog-api";
import { authorSchema } from "@/lib/schemas";

export const dynamic = "force-dynamic";

export default async function AuthorsPage({ searchParams }) {
  const params = await searchParams;
  const page = await catalogApi.listAuthors(pageParams(params, { sort: params.sort || "lastName,asc" }));
  return <EntityManager title="Authors" description="Maintain writer records used by books." page={page} searchParams={params} schema={authorSchema} saveAction={saveAuthorAction} deleteAction={deleteAuthorAction} displayName="author" fields={[
    { name: "firstName", label: "First name" },
    { name: "lastName", label: "Last name" },
    { name: "biography", label: "Biography", type: "textarea" },
    { name: "birthDate", label: "Birth date", type: "date" },
    { name: "deathDate", label: "Death date", type: "date" },
    { name: "nationality", label: "Nationality" },
  ]} />;
}
