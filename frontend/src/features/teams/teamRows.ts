import type { Schemas } from '@/api/client'
import { toDerived, toTotals, type Derived, type Totals } from '@/api/statModels'
import type { Gender } from '@/utils/labels'

export type TeamRow = {
    id: number
    name: string
    countryCode: string | null
    gender: Gender | null
    matches: number
    wins: number
    losses: number
    setsWon: number
    setsLost: number
    opponentErrorPoints: number
    totals: Totals
    derived: Derived
}

export function toTeamRow(dto: Schemas['TeamStatisticsResponse']): TeamRow {
    return {
        id: dto.teamId ?? 0,
        name: dto.name ?? '—',
        countryCode: dto.countryCode ?? null,
        gender: dto.gender === 'MEN' || dto.gender === 'WOMEN' ? dto.gender : null,
        matches: dto.matches ?? 0,
        wins: dto.wins ?? 0,
        losses: dto.losses ?? 0,
        setsWon: dto.setsWon ?? 0,
        setsLost: dto.setsLost ?? 0,
        opponentErrorPoints: dto.opponentErrorPoints ?? 0,
        totals: toTotals(dto.totals),
        derived: toDerived(dto.derived),
    }
}