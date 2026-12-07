import { createContext, useContext } from 'react'

export type CompareKind = 'player' | 'team'

export type CompareItem = {
    kind: CompareKind
    id: number
    name: string
    countryCode: string | null
    /** Druga linijka na kartach: reprezentacja zawodnika albo płeć drużyny. */
    subtitle: string
}

/** Skąd użytkownik dodał pozycję; z tego wynika domyślny zakres porównania. */
export type ScopeHint = { tournamentId?: number; matchId?: number }

export const MAX_COMPARE_ITEMS = 6

export function itemKey(item: Pick<CompareItem, 'kind' | 'id'>): string {
    return `${item.kind}:${item.id}`
}

export type CompareContextValue = {
    items: CompareItem[]
    kind: CompareKind | null
    hint: ScopeHint | null
    has: (item: CompareItem) => boolean
    /** Powód, dla którego nie można dodać pozycji; null = można. */
    blockReason: (item: CompareItem) => string | null
    toggle: (item: CompareItem, hint?: ScopeHint) => void
    remove: (item: CompareItem) => void
    clear: () => void
}

export const CompareContext = createContext<CompareContextValue | null>(null)

export function useCompare(): CompareContextValue {
    const value = useContext(CompareContext)
    if (!value) {
        throw new Error('useCompare musi być użyty wewnątrz CompareProvider')
    }
    return value
}