"use client";

import { AlertTriangle } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";

export default function Error({ error, reset }) {
  return (
    <Card>
      <CardContent className="grid gap-4 p-8 text-center">
        <AlertTriangle className="mx-auto text-destructive" />
        <div>
          <h1 className="text-lg font-semibold">Something went wrong</h1>
          <p className="mt-1 text-sm text-muted-foreground">{error.message}</p>
        </div>
        <Button className="mx-auto" onClick={reset}>Try again</Button>
      </CardContent>
    </Card>
  );
}
