import { cn } from "@/lib/utils";

type BaseProps = { label: string; required?: boolean; hint?: string; error?: string; className?: string };
type InputProps = BaseProps & React.InputHTMLAttributes<HTMLInputElement>;

export function FormInput({ label, required, hint, error, className, ...props }: InputProps) {
  return <label className={cn("field", className)}>{label}{required && <span className="text-red-500"> *</span>}<input {...props} />{hint && <span className="text-xs font-normal text-muted">{hint}</span>}{error && <span className="text-xs text-red-600">{error}</span>}</label>;
}

type SelectProps = BaseProps & React.SelectHTMLAttributes<HTMLSelectElement>;
export function FormSelect({ label, required, error, className, children, ...props }: SelectProps) {
  return <label className={cn("field", className)}>{label}{required && <span className="text-red-500"> *</span>}<select {...props}>{children}</select>{error && <span className="text-xs text-red-600">{error}</span>}</label>;
}

type TextareaProps = BaseProps & React.TextareaHTMLAttributes<HTMLTextAreaElement>;
export function FormTextarea({ label, required, error, className, ...props }: TextareaProps) {
  return <label className={cn("field", className)}>{label}{required && <span className="text-red-500"> *</span>}<textarea {...props} />{error && <span className="text-xs text-red-600">{error}</span>}</label>;
}