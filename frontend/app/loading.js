export default function Loading() {
  return (
    <div className="grid gap-4">
      <div className="h-10 w-64 animate-pulse rounded-md bg-muted" />
      <div className="h-64 animate-pulse rounded-lg bg-muted" />
    </div>
  );
}
