import { useQueries } from '@tanstack/react-query'
import { api, unwrap } from '@/api/client'
import { keys } from '@/api/queryKeys'
import { toDerived, toTotals } from '@/api/statModels'
import { toPlayerRow, type PlayerRow } from '@/features/players/playerRows'
import { toTeamRow, type TeamRow } from '@/features/teams/teamRows'
import type { CompareItem } from './compareContext'
import { compareColors, type Entry } from './compareMetrics'
import { scopeToFilters, type Scope } from './scope'

const emptyTotals = toTotals(undefined)
const emptyDerived = toDerived(undefined)

/** Jedno zapytanie na pozycję: statystyki zawodnika lub reprezentacji w wybranym zakresie. */
export function useCompareData(items: CompareItem[], scope: Scope, enabled: boolean) {
    const filters = scopeToFilters(scope)

    const results = useQueries({
        queries: items.map((item) => {
            if (item.kind === 'player') {
                const query = { ...filters, playerId: item.id }
                return {
                    queryKey: keys.playerStatistics(query),
                    queryFn: async (): Promise<(PlayerRow | TeamRow)[]> =>
                        unwrap(
                            await api.GET('/api/statistics/players', { params: { query } }),
                        ).map(toPlayerRow),
                    enabled,
                }
            }

            const query = { ...filters, teamId: item.id }
            return {
                queryKey: keys.teamStatistics(query),
                queryFn: async (): Promise<(PlayerRow | TeamRow)[]> =>
                    unwrap(
                        await api.GET('/api/statistics/teams', { params: { query } }),
                    ).map(toTeamRow),
                enabled,
            }
        }),
    })

    const entries: Entry[] = items.map((item, index) => {
        const color = compareColors[index % compareColors.length]
        const rows = enabled ? (results[index]?.data ?? []) : []
        // Zawodnik mógł grać w kilku drużynach: bierzemy tę, w której zagrał najwięcej meczów.
        const row = [...rows].sort((a, b) => b.matches - a.matches)[0]

        if (!row) {
            return {
                item,
                color,
                found: false,
                matches: 0,
                totals: emptyTotals,
                derived: emptyDerived,
                team: null,
            }
        }

        return {
            item,
            color,
            found: true,
            matches: row.matches,
            totals: row.totals,
            derived: row.derived,
            team:
                'wins' in row
                    ? {
                        wins: row.wins,
                        losses: row.losses,
                        setsWon: row.setsWon,
                        setsLost: row.setsLost,
                        opponentErrorPoints: row.opponentErrorPoints,
                    }
                    : null,
        }
    })

    return {
        entries,
        isPending: enabled && results.some((result) => result.isPending),
        error: results.find((result) => result.isError)?.error ?? null,
    }
}