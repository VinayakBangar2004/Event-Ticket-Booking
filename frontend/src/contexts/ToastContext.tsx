import { createContext, useCallback, useContext, useState, type ReactNode } from 'react'
import { Check, CircleAlert, X } from 'lucide-react'
type Toast = { id: number; message: string; kind: 'success' | 'error' }
const ToastContext = createContext<{ notify: (message: string, kind?: Toast['kind']) => void } | null>(null)
export function ToastProvider({ children }: { children: ReactNode }) {
  const [toasts, setToasts] = useState<Toast[]>([])
  const notify = useCallback((message: string, kind: Toast['kind'] = 'success') => { const id = Date.now() + Math.random(); setToasts((old) => [...old, { id, message, kind }]); window.setTimeout(() => setToasts((old) => old.filter((item) => item.id !== id)), 3800) }, [])
  return <ToastContext.Provider value={{ notify }}>{children}<div className="toast-stack" aria-live="polite">{toasts.map((toast) => <div className={`toast toast-${toast.kind}`} key={toast.id}><span className="toast-icon">{toast.kind === 'success' ? <Check size={17} /> : <CircleAlert size={17} />}</span><span>{toast.message}</span><button aria-label="Dismiss notification" onClick={() => setToasts((old) => old.filter((item) => item.id !== toast.id))}><X size={16} /></button></div>)}</div></ToastContext.Provider>
}
export function useToast() { const value = useContext(ToastContext); if (!value) throw new Error('useToast must be used within ToastProvider'); return value.notify }
