import type { StatisticsFilters } from '@/api/statModels'
import { parseId } from '@/utils/ids'
import type { ScopeHint } from './compareContext'

/** Z jakich danych liczymy porównanie. Pusty zakres dat oznacza wszystkie dane. */
export type Scope =
    | { type: 'match'; matchId: number; tournamentId: number | null }
    | { type: 'tournament'; tournamentId: number }
    | { type: 'dates'; from: string; to: string }

const DATE = /^\d{4}-\d{2}-\d{2}$/

const readId = (value: string | null): number | null => parseId(value) ?? null

/** Zakres z adresu strony; bez parametrów bierzemy ten, z którego dodano pozycje. */
export function scopeFromParams(params: URLSearchParams, hint: ScopeHint | null): Scope {
    const type = params.get('scope')
    const matchId = readId(params.get('matchId'))
    const tournamentId = readId(params.get('tournamentId'))

    if (type === 'match' && matchId !== null) {
        return { type: 'match', matchId, tournamentId }
    }
    if (type === 'tournament' && tournamentId !== null) {
        return { type: 'tournament', tournamentId }
    }
    if (type === 'dates') {
        const from = params.get('from') ?? ''
        const to = params.get('to') ?? ''
        return { type: 'dates', from: DATE.test(from) ? from : '', to: DATE.test(to) ? to : '' }
    }

    if (hint?.matchId) {
        return { type: 'match', matchId: hint.matchId, tournamentId: hint.tournamentId ?? null }
    }
    if (hint?.tournamentId) {
        return { type: 'tournament', tournamentId: hint.tournamentId }
    }
    return { type: 'dates', from: '', to: '' }
}

export function scopeToParams(scope: Scope): URLSearchParams {
    const params = new URLSearchParams({ scope: scope.type })

    if (scope.type === 'match') {
        params.set('matchId', String(scope.matchId))
        if (scope.tournamentId !== null) params.set('tournamentId', String(scope.tournamentId))
    } else if (scope.type === 'tournament') {
        params.set('tournamentId', String(scope.tournamentId))
    } else {
        if (scope.from) params.set('from', scope.from)
        if (scope.to) params.set('to', scope.to)
    }

    return params
}

/** Filtry zapytania do backendu odpowiadające zakresowi. */
export function scopeToFilters(scope: Scope): StatisticsFilters {
    if (scope.type === 'match') return { matchId: scope.matchId }
    if (scope.type === 'tournament') return { tournamentId: scope.tournamentId }
    return { from: scope.from || undefined, to: scope.to || undefined }
}

export function isScopeValid(scope: Scope): boolean {
    return !(scope.type === 'dates' && scope.from && scope.to && scope.from > scope.to)
}

/** Adres strony porównania z domyślnym zakresem wynikającym z miejsca dodania pozycji. */
export function compareUrl(hint: ScopeHint | null): string {
    if (hint?.matchId) {
        const query = scopeToParams({
            type: 'match',
            matchId: hint.matchId,
            tournamentId: hint.tournamentId ?? null,
        })
        return `/compare?${query}`
    }
    if (hint?.tournamentId) {
        return `/compare?${scopeToParams({ type: 'tournament', tournamentId: hint.tournamentId })}`
    }
    return '/compare'
}