import type { ReactNode } from 'react'

export function Loading() {
    return <p className="py-8 text-center text-slate-500">Ładowanie…</p>
}

export function ErrorBox({ error }: { error: unknown }) {
    const message = error instanceof Error ? error.message : 'Nieznany błąd'
    return (
        <div className="rounded border border-red-200 bg-red-50 p-4 text-red-700">
            Nie udało się pobrać danych: {message}
        </div>
    )
}

export function Empty({ children }: { children: ReactNode }) {
    return <p className="py-8 text-center text-slate-500">{children}</p>
}