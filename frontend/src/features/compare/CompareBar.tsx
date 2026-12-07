import { Link, useLocation } from 'react-router-dom'
import { useCompare } from './compareContext'
import { compareUrl } from './scope'

/** Przycisk „Porównaj (n)" w prawym dolnym rogu, widoczny na każdej stronie. */
export function CompareBar() {
    const { items, hint, clear } = useCompare()
    const { pathname } = useLocation()

    if (items.length === 0 || pathname.startsWith('/compare')) return null

    return (
        <div className="fixed bottom-4 right-4 z-40 flex items-center overflow-hidden rounded-lg bg-slate-900 text-white shadow-lg">
            <button
                type="button"
                onClick={clear}
                title="Wyczyść porównanie"
                aria-label="Wyczyść porównanie"
                className="px-3 py-3 text-slate-300 hover:bg-white/10 hover:text-white"
            >
                ✕
            </button>
            <Link
                to={compareUrl(hint)}
                className="bg-orange-500 px-4 py-3 font-semibold hover:bg-orange-600"
            >
                Porównaj ({items.length})
            </Link>
        </div>
    )
}