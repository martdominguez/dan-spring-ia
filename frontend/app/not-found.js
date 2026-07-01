import Link from "next/link";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";

export default function NotFound() {
  return (
    <Card>
      <CardContent className="grid gap-4 p-8 text-center">
        <h1 className="text-xl font-semibold">Page or resource not found</h1>
        <p className="text-sm text-muted-foreground">The requested catalog resource does not exist.</p>
        <Button asChild className="mx-auto"><Link href="/dashboard">Go to dashboard</Link></Button>
      </CardContent>
    </Card>
  );
}
