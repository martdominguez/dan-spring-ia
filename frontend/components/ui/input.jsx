import { cn } from "@/lib/utils";

export function Input({ className, ...props }) {
  return <input className={cn("h-10 w-full rounded-md border border-border bg-card px-3 text-sm shadow-sm", className)} {...props} />;
}

export function Textarea({ className, ...props }) {
  return <textarea className={cn("min-h-24 w-full rounded-md border border-border bg-card px-3 py-2 text-sm shadow-sm", className)} {...props} />;
}

export function Select({ className, children, ...props }) {
  return <select className={cn("h-10 w-full rounded-md border border-border bg-card px-3 text-sm shadow-sm", className)} {...props}>{children}</select>;
}
