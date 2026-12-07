import { useEffect, useRef, type ReactNode } from 'react'

/** Okno modalne (natywny <dialog>): Esc zamyka, kliknięcie tła też. Montuj je tylko wtedy, gdy ma być otwarte. */
export function Dialog({
                           label,
                           onClose,
                           children,
                       }: {
    label: string
    onClose: () => void
    children: ReactNode
}) {
    const ref = useRef<HTMLDialogElement>(null)

    useEffect(() => {
        const dialog = ref.current
        if (dialog && !dialog.open) dialog.showModal()
    }, [])

    return (
        <dialog
            ref={ref}
            aria-label={label}
            onClose={onClose}
            onClick={(event) => {
                // Kliknięcie w okno nie może dojść do klikalnego wiersza, w którym ono leży.
                event.stopPropagation()
                if (event.target === event.currentTarget) onClose()
            }}
            className="m-auto max-h-[90vh] w-[min(92vw,40rem)] overflow-y-auto rounded-lg p-0 shadow-xl backdrop:bg-black/50"
        >
            {children}
        </dialog>
    )
}