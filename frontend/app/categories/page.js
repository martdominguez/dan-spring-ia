import { deleteCategoryAction, saveCategoryAction } from "@/app/actions/catalog-actions";
import { EntityManager } from "@/components/entities/entity-manager";
import { catalogApi, pageParams } from "@/lib/catalog-api";
import { categorySchema } from "@/lib/schemas";

export const dynamic = "force-dynamic";

export default async function CategoriesPage({ searchParams }) {
  const params = await searchParams;
  const page = await catalogApi.listCategories(pageParams(params, { sort: params.sort || "name,asc" }));
  return <EntityManager title="Categories" description="Organize books into broad catalog groups." page={page} searchParams={params} schema={categorySchema} saveAction={saveCategoryAction} deleteAction={deleteCategoryAction} displayName="category" fields={[
    { name: "name", label: "Name" },
    { name: "description", label: "Description", type: "textarea" },
  ]} />;
}
