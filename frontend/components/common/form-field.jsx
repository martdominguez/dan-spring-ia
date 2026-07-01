import { Label } from "@/components/ui/label";
import { Input, Select, Textarea } from "@/components/ui/input";

export function Field({ label, error, children }) {
  return (
    <label className="grid gap-1.5">
      <Label>{label}</Label>
      {children}
      {error ? <span className="text-xs text-destructive">{error.message || error}</span> : null}
    </label>
  );
}

export function TextField({ label, error, register, textarea = false, ...props }) {
  const Control = textarea ? Textarea : Input;
  return (
    <Field label={label} error={error}>
      <Control {...register} {...props} />
    </Field>
  );
}

export function SelectField({ label, error, register, children, ...props }) {
  return (
    <Field label={label} error={error}>
      <Select {...register} {...props}>{children}</Select>
    </Field>
  );
}
