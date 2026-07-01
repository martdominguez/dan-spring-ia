import Link from "next/link";
import { ChevronLeft, ChevronRight } from "lucide-react";
import { Button } from "@/components/ui/button";

function pageHref(searchParams, page) {
  const params = new URLSearchParams(searchParams);
  params.set("page", page);
  return `?${params.toString()}`;
}

export function Pagination({ page, searchParams }) {
  if (!page || page.totalPages <= 1) return null;
  return (
    <div className="flex items-center justify-between border-t border-border px-1 pt-4 text-sm text-muted-foreground">
      <span>Page {page.number + 1} of {page.totalPages}</span>
      <div className="flex gap-2">
        <Button asChild variant="outline" size="sm" className={page.first ? "pointer-events-none opacity-50" : ""}>
          <Link href={pageHref(searchParams, Math.max(0, page.number - 1))}><ChevronLeft size={16} /> Previous</Link>
        </Button>
        <Button asChild variant="outline" size="sm" className={page.last ? "pointer-events-none opacity-50" : ""}>
          <Link href={pageHref(searchParams, page.number + 1)}>Next <ChevronRight size={16} /></Link>
        </Button>
      </div>
    </div>
  );
}
