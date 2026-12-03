import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import './index.css'
import App from './App.tsx'
import { AuthProvider } from './services/AuthProvider.tsx'
import { Toaster } from 'sonner'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <AuthProvider>
      <>
        <App />
        <Toaster
          position="top-right"
          richColors
          closeButton
          visibleToasts={4}
          toastOptions={{
            duration: 5000,
            style: {
              borderRadius: 0,
              border: '1px solid var(--line)',
              fontFamily: 'inherit',
              paddingRight: 48,
            },
            classNames: { closeButton: 'toast-close-button' },
          }}
        />
      </>
    </AuthProvider>
  </StrictMode>,
)
