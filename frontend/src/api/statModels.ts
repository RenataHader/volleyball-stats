import type { PlayerPosition } from '@/utils/labels'
import type { Schemas } from './client'

export type Totals = {
    points: number
    attackAttempts: number
    attackPoints: number
    attackErrors: number
    blockPoints: number
    blockErrors: number
    serveAttempts: number
    aces: number
    serveErrors: number
    receptionAttempts: number
    receptionExcellent: number
    receptionErrors: number
    digAttempts: number
    digExcellent: number
    digErrors: number
}

/** Wskaźniki policzone w backendzie (ułamki 0–1, null = brak prób). */
export type Derived = {
    attackPercent: number | null
    receptionPerfectPercent: number | null
    digPercent: number | null
    ownErrors: number
}

/** Sumy i wskaźniki jednego zawodnika lub drużyny: wspólny kształt dla meczu, seta i turnieju. */
export type StatLine = { totals: Totals; derived: Derived }

/** Filtry silnika statystyk; odpowiadają parametrom backendu. */
export type StatisticsFilters = {
    tournamentId?: number
    teamId?: number
    gender?: 'MEN' | 'WOMEN'
    position?: PlayerPosition
    opponentTeamId?: number
    from?: string
    to?: string
    minAttackAttempts?: number
    playerId?: number
    matchId?: number
    /** Fragment imienia i nazwiska zawodnika albo nazwy reprezentacji. */
    search?: string
}

export function toTotals(dto: Schemas['StatTotals'] | undefined): Totals {
    return {
        points: dto?.points ?? 0,
        attackAttempts: dto?.attackAttempts ?? 0,
        attackPoints: dto?.attackPoints ?? 0,
        attackErrors: dto?.attackErrors ?? 0,
        blockPoints: dto?.blockPoints ?? 0,
        blockErrors: dto?.blockErrors ?? 0,
        serveAttempts: dto?.serveAttempts ?? 0,
        aces: dto?.aces ?? 0,
        serveErrors: dto?.serveErrors ?? 0,
        receptionAttempts: dto?.receptionAttempts ?? 0,
        receptionExcellent: dto?.receptionExcellent ?? 0,
        receptionErrors: dto?.receptionErrors ?? 0,
        digAttempts: dto?.digAttempts ?? 0,
        digExcellent: dto?.digExcellent ?? 0,
        digErrors: dto?.digErrors ?? 0,
    }
}

export function toDerived(dto: Schemas['DerivedStats'] | undefined): Derived {
    return {
        attackPercent: dto?.attackPercent ?? null,
        receptionPerfectPercent: dto?.receptionPerfectPercent ?? null,
        digPercent: dto?.digPercent ?? null,
        ownErrors: dto?.ownErrors ?? 0,
    }
}
export function toStatLine(
    dto: { totals?: Schemas['StatTotals']; derived?: Schemas['DerivedStats'] } | undefined,
): StatLine {
    return { totals: toTotals(dto?.totals), derived: toDerived(dto?.derived) }
}
