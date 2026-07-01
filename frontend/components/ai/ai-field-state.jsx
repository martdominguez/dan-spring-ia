export function FieldStateBadge({ state }) {
  const labels = {
    ai: "AI suggestion",
    edited: "User edited",
    original: "Catalog value",
  };
  const classes = {
    ai: "border-amber-300 bg-amber-50 text-amber-800",
    edited: "border-primary/30 bg-[#e9f5f2] text-primary",
    original: "border-border bg-muted text-muted-foreground",
  };
  if (!state) return null;
  return (
    <span className={`w-fit rounded border px-2 py-0.5 text-[11px] font-medium ${classes[state]}`}>
      {labels[state]}
    </span>
  );
}
