import { PageHeader } from "@/components/common/page-header";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { catalogBaseUrl } from "@/lib/catalog-api";
import { intelligenceBaseUrl } from "@/lib/intelligence-api";

export default function SettingsPage() {
  return (
    <>
      <PageHeader title="Settings" description="Runtime configuration for the frontend." />
      <Card>
        <CardHeader><CardTitle>Environment</CardTitle></CardHeader>
        <CardContent className="grid gap-2 text-sm">
          <div className="flex flex-col gap-1 sm:flex-row sm:justify-between">
            <span className="text-muted-foreground">Catalog API base URL</span>
            <code className="rounded bg-muted px-2 py-1">{catalogBaseUrl()}</code>
          </div>
          <div className="flex flex-col gap-1 sm:flex-row sm:justify-between">
            <span className="text-muted-foreground">Intelligence API base URL</span>
            <code className="rounded bg-muted px-2 py-1">{intelligenceBaseUrl()}</code>
          </div>
          <p className="text-muted-foreground">Set NEXT_PUBLIC_CATALOG_API and NEXT_PUBLIC_INTELLIGENCE_API in the deployment environment or Docker Compose.</p>
        </CardContent>
      </Card>
    </>
  );
}
