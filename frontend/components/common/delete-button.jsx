"use client";

import { Trash2 } from "lucide-react";
import { useOptimistic, useTransition } from "react";
import { Button } from "@/components/ui/button";

export function DeleteButton({ id, action, label }) {
  const [pending, startTransition] = useTransition();
  const [optimisticDeleted, setOptimisticDeleted] = useOptimistic(false);
  if (optimisticDeleted) return null;
  return (
    <Button
      type="button"
      variant="ghost"
      size="icon"
      aria-label={label}
      disabled={pending}
      onClick={() => {
        if (!window.confirm("Delete this record?")) return;
        startTransition(async () => {
          setOptimisticDeleted(true);
          await action(id);
        });
      }}
    >
      <Trash2 size={16} />
    </Button>
  );
}
