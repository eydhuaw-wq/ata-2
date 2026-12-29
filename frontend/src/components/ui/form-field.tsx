import { cn } from "@/lib/utils";

type BaseProps = { label: string; required?: boolean; hint?: string; error?: string; className?: string };
type InputProps = BaseProps & React.InputHTMLAttributes<HTMLInputElement>;

export function FormInput({ label, required, hint, error, className, ...props }: InputProps) {
  return <label className={cn("field", className)}><span className="field-label">{label}</span><input required={required} {...props} />{hint && <span className="field-hint text-xs font-normal text-muted">{hint}</span>}{error && <span className="field-error text-xs text-red-600">{error}</span>}</label>;
}

type SelectProps = BaseProps & React.SelectHTMLAttributes<HTMLSelectElement>;
export function FormSelect({ label, required, error, className, children, ...props }: SelectProps) {
  return <label className={cn("field", className)}><span className="field-label">{label}</span><select required={required} {...props}>{children}</select>{error && <span className="field-error text-xs text-red-600">{error}</span>}</label>;
}

type TextareaProps = BaseProps & React.TextareaHTMLAttributes<HTMLTextAreaElement>;
export function FormTextarea({ label, required, error, className, ...props }: TextareaProps) {
  return <label className={cn("field", className)}><span className="field-label">{label}</span><textarea required={required} {...props} />{error && <span className="field-error text-xs text-red-600">{error}</span>}</label>;
}