import type { Schemas } from '@/api/client'
import { toDerived, toTotals, type Derived, type Totals } from '@/api/statModels'
import { toPosition, type PlayerPosition } from '@/utils/labels'

export type PlayerRow = {
    key: string
    playerId: number
    name: string
    surname: string
    teamName: string
    countryCode: string | null
    position: PlayerPosition
    matches: number
    totals: Totals
    teamId: number | null
    derived: Derived
}

export function toPlayerRow(dto: Schemas['PlayerStatisticsResponse']): PlayerRow {
    return {
        key: `${dto.playerId}:${dto.teamId}`,
        playerId: dto.playerId ?? 0,
        name: dto.name ?? '',
        surname: dto.surname ?? '',
        teamName: dto.teamName ?? '—',
        countryCode: dto.countryCode ?? null,
        position: toPosition(dto.position),
        matches: dto.matches ?? 0,
        totals: toTotals(dto.totals),
        teamId: dto.teamId ?? null,
        derived: toDerived(dto.derived),
    }
}