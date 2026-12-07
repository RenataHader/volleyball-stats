import type { Schemas } from '@/api/client'
import { formatDay } from '@/utils/format'

type MatchSummaryDto = Schemas['MatchSummaryResponse']

export type SideView = {
    teamId: number | null
    name: string
    countryCode: string | null
    setsWon: number | null
}

export type MatchRowData = {
    id: number
    date: Date | null
    status: string
    team1: SideView
    team2: SideView
}

function toSide(side: MatchSummaryDto['team1']): SideView {
    return {
        teamId: side?.teamId ?? null,
        name: side?.name ?? '—',
        countryCode: side?.countryCode ?? null,
        setsWon: side?.setsWon ?? null,
    }
}

export function toMatchRow(dto: MatchSummaryDto): MatchRowData {
    return {
        id: dto.id ?? 0,
        date: dto.matchDate ? new Date(dto.matchDate) : null,
        status: dto.status ?? '',
        team1: toSide(dto.team1),
        team2: toSide(dto.team2),
    }
}

/** Grupuje mecze po dniu, zachowując kolejność z backendu (od najnowszych). */
export function groupByDay(
    rows: MatchRowData[],
): { label: string; rows: MatchRowData[] }[] {
    const groups = new Map<string, MatchRowData[]>()
    for (const row of rows) {
        const label = formatDay(row.date) ?? 'Termin nieznany'
        const list = groups.get(label) ?? []
        list.push(row)
        groups.set(label, list)
    }
    return [...groups].map(([label, items]) => ({ label, rows: items }))
}