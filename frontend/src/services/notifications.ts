import { toast } from 'sonner'

const duration = 5000

export const notify = {
  info: (message: string, description?: string) => toast.info(message, { description, duration }),
  success: (message: string, description?: string) =>
    toast.success(message, { description, duration }),
  warning: (message: string, description?: string) =>
    toast.warning(message, { description, duration }),
  error: (message: string, description?: string) => toast.error(message, { description, duration }),
}

export function errorMessage(error: unknown, fallback: string) {
  return error instanceof Error ? error.message : fallback
}
