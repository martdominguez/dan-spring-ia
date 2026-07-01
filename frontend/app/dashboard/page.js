import Link from "next/link";
import { BookOpen, Building2, LibraryBig, Tags, UsersRound } from "lucide-react";
import { PageHeader } from "@/components/common/page-header";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { catalogApi } from "@/lib/catalog-api";

export const dynamic = "force-dynamic";

const cards = [
  ["Books", "books", BookOpen],
  ["Authors", "authors", UsersRound],
  ["Publishers", "publishers", Building2],
  ["Categories", "categories", LibraryBig],
  ["Tags", "tags", Tags],
];

export default async function DashboardPage() {
  // Server Component read: dashboard counts are fetched before rendering HTML.
  const data = await catalogApi.dashboard();
  return (
    <>
      <PageHeader
        title="Dashboard"
        description="Catalog overview from the book-catalog-service REST API."
        actions={<Button asChild><Link href="/books/new">Add book</Link></Button>}
      />
      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-5">
        {cards.map(([label, key, Icon]) => (
          <Card key={key}>
            <CardContent className="flex items-center justify-between p-5">
              <div>
                <p className="text-sm text-muted-foreground">{label}</p>
                <p className="mt-2 text-3xl font-semibold">{data[key]?.totalElements ?? 0}</p>
              </div>
              <Icon className="text-primary" />
            </CardContent>
          </Card>
        ))}
      </div>
      <Card>
        <CardHeader><CardTitle>Teaching focus</CardTitle></CardHeader>
        <CardContent className="grid gap-2 text-sm text-muted-foreground">
          <p>This phase intentionally consumes only the catalog REST API.</p>
          <p>AI screens are placeholders until the book-intelligence-service is introduced later.</p>
        </CardContent>
      </Card>
    </>
  );
}
