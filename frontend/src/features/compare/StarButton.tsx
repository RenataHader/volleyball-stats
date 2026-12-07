import { useCompare, type CompareItem, type ScopeHint } from './compareContext'

/** Gwiazdka „dodaj do porównania": po kliknięciu robi się żółta. */
export function StarButton({
                               item,
                               hint,
                               className = '',
                           }: {
    item: CompareItem
    hint?: ScopeHint
    className?: string
}) {
    const { has, blockReason, toggle } = useCompare()
    const selected = has(item)
    const reason = selected ? null : blockReason(item)
    const label = selected
        ? `Usuń z porównania: ${item.name}`
        : `Dodaj do porównania: ${item.name}`

    return (
        <button
            type="button"
            aria-pressed={selected}
            aria-disabled={reason !== null}
            aria-label={label}
            title={reason ?? label}
            onClick={(event) => {
                // Gwiazdka bywa w klikalnym wierszu; nie otwieramy wtedy profilu ani okna.
                event.stopPropagation()
                if (reason === null) toggle(item, hint)
            }}
            className={`inline-flex h-8 w-8 shrink-0 items-center justify-center rounded-full hover:bg-slate-100 ${
                reason !== null ? 'cursor-not-allowed opacity-40' : ''
            } ${className}`}
        >
            <svg
                viewBox="0 0 24 24"
                className={`h-6 w-6 ${
                    selected ? 'fill-amber-400 stroke-amber-500' : 'fill-none stroke-slate-500'
                }`}
                strokeWidth="1.8"
                strokeLinejoin="round"
                aria-hidden="true"
            >
                <path d="M12 2.8l2.9 5.9 6.5.9-4.7 4.6 1.1 6.5L12 17.6l-5.8 3.1 1.1-6.5L2.6 9.6l6.5-.9L12 2.8z" />
            </svg>
        </button>
    )
}