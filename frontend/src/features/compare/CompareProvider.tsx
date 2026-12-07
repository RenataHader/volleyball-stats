import { useMemo, type ReactNode } from 'react'
import { useLocalStorageState } from '@/utils/useLocalStorageState'
import {
    CompareContext,
    MAX_COMPARE_ITEMS,
    itemKey,
    type CompareContextValue,
    type CompareItem,
    type ScopeHint,
} from './compareContext'

const STORAGE_KEY = 'volleyball-compare'

type State = { items: CompareItem[]; hint: ScopeHint | null }

const empty: State = { items: [], hint: null }

function isItem(value: unknown): value is CompareItem {
    if (typeof value !== 'object' || value === null) return false
    const item = value as Record<string, unknown>
    return (
        (item.kind === 'player' || item.kind === 'team') &&
        typeof item.id === 'number' &&
        typeof item.name === 'string'
    )
}

/** Odczyt zapisanego stanu; błędne dane traktujemy jak brak (hook zacznie od pustej listy). */
function parse(raw: string): State | null {
    const parsed = JSON.parse(raw) as { items?: unknown; hint?: ScopeHint | null }
    const items = Array.isArray(parsed.items) ? parsed.items.filter(isItem) : []
    const kind = items[0]?.kind
    const sameKind = items.filter((item) => item.kind === kind)

    return { items: sameKind.slice(0, MAX_COMPARE_ITEMS), hint: parsed.hint ?? null }
}

export function CompareProvider({ children }: { children: ReactNode }) {
    const [state, setState] = useLocalStorageState<State>(STORAGE_KEY, empty, parse)

    const value = useMemo<CompareContextValue>(() => {
        const kind = state.items[0]?.kind ?? null
        const has = (item: CompareItem) =>
            state.items.some((existing) => itemKey(existing) === itemKey(item))

        return {
            items: state.items,
            kind,
            hint: state.hint,
            has,
            blockReason: (item) => {
                if (has(item)) return null
                if (kind !== null && kind !== item.kind) {
                    return kind === 'player'
                        ? 'Najpierw wyczyść porównanie zawodników'
                        : 'Najpierw wyczyść porównanie reprezentacji'
                }
                if (state.items.length >= MAX_COMPARE_ITEMS) {
                    return `Można porównać najwyżej ${MAX_COMPARE_ITEMS} pozycji`
                }
                return null
            },
            toggle: (item, hint) =>
                setState((previous) => {
                    const key = itemKey(item)

                    if (previous.items.some((existing) => itemKey(existing) === key)) {
                        const items = previous.items.filter((existing) => itemKey(existing) !== key)
                        return { items, hint: items.length > 0 ? previous.hint : null }
                    }

                    const previousKind = previous.items[0]?.kind
                    if (previousKind !== undefined && previousKind !== item.kind) return previous
                    if (previous.items.length >= MAX_COMPARE_ITEMS) return previous

                    return { items: [...previous.items, item], hint: hint ?? previous.hint }
                }),
            remove: (item) =>
                setState((previous) => {
                    const items = previous.items.filter(
                        (existing) => itemKey(existing) !== itemKey(item),
                    )
                    return { items, hint: items.length > 0 ? previous.hint : null }
                }),
            clear: () => setState(empty),
        }
    }, [state, setState])

    return <CompareContext.Provider value={value}>{children}</CompareContext.Provider>
}