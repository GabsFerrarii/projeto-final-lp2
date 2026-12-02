import type { ReactNode } from 'react'

type FormFieldProps = {
  label: string
  children: ReactNode
  className?: string
}

export default function FormField({ label, children, className }: FormFieldProps) {
  return (
    <label className={className}>
      {label}
      {children}
    </label>
  )
}
