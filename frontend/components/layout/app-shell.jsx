"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { BookMarked, Menu, X } from "lucide-react";
import { useState } from "react";
import { Button } from "@/components/ui/button";
import { cn } from "@/lib/utils";
import { navItems } from "./nav-items";

function NavLinks({ onNavigate }) {
  const pathname = usePathname();
  return (
    <nav className="grid gap-1">
      {navItems.map((item) => {
        const Icon = item.icon;
        const active = pathname === item.href || pathname.startsWith(`${item.href}/`);
        return (
          <Link
            key={item.href}
            href={item.href}
            onClick={onNavigate}
            className={cn(
              "flex items-center gap-3 rounded-md px-3 py-2 text-sm font-medium text-muted-foreground hover:bg-muted hover:text-foreground",
              active && "bg-muted text-foreground"
            )}
          >
            <Icon size={18} />
            {item.label}
          </Link>
        );
      })}
    </nav>
  );
}

export function AppShell({ children }) {
  const [open, setOpen] = useState(false);
  return (
    <div className="min-h-screen lg:grid lg:grid-cols-[260px_1fr]">
      <aside className="hidden border-r border-border bg-card lg:block">
        <div className="sticky top-0 flex h-screen flex-col p-4">
          <Link href="/dashboard" className="mb-6 flex items-center gap-3 px-2 text-lg font-semibold">
            <BookMarked className="text-primary" />
            Book Library
          </Link>
          <NavLinks />
          <div className="mt-auto rounded-md bg-muted p-3 text-xs text-muted-foreground">
            Catalog-only frontend. AI features are intentionally deferred.
          </div>
        </div>
      </aside>
      <div className="flex min-h-screen flex-col">
        <header className="sticky top-0 z-20 flex h-14 items-center justify-between border-b border-border bg-card/95 px-4 backdrop-blur lg:px-6">
          <Button variant="ghost" size="icon" className="lg:hidden" onClick={() => setOpen(true)} aria-label="Open navigation">
            <Menu size={20} />
          </Button>
          <div className="hidden text-sm text-muted-foreground sm:block">Book Catalog Service</div>
          <div className="text-xs font-medium text-muted-foreground">REST API</div>
        </header>
        {open ? (
          <div className="fixed inset-0 z-30 bg-black/30 lg:hidden">
            <div className="h-full w-[280px] bg-card p-4 shadow-xl">
              <div className="mb-6 flex items-center justify-between">
                <Link href="/dashboard" className="flex items-center gap-3 font-semibold" onClick={() => setOpen(false)}>
                  <BookMarked className="text-primary" /> Book Library
                </Link>
                <Button variant="ghost" size="icon" onClick={() => setOpen(false)} aria-label="Close navigation">
                  <X size={20} />
                </Button>
              </div>
              <NavLinks onNavigate={() => setOpen(false)} />
            </div>
          </div>
        ) : null}
        <main className="flex-1 p-4 lg:p-6">
          <div className="mx-auto grid w-full max-w-7xl gap-6">{children}</div>
        </main>
        <footer className="border-t border-border px-4 py-4 text-center text-xs text-muted-foreground">
          Book Library frontend for teaching Spring REST and Next.js integration.
        </footer>
      </div>
    </div>
  );
}
