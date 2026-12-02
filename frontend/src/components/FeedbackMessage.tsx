type FeedbackMessageProps = {
  message: string
  tone?: 'success' | 'error'
}

export default function FeedbackMessage({ message, tone = 'success' }: FeedbackMessageProps) {
  return (
    <p
      className={tone === 'error' ? 'error' : 'feedback-success'}
      role={tone === 'error' ? 'alert' : 'status'}
    >
      {message}
    </p>
  )
}
