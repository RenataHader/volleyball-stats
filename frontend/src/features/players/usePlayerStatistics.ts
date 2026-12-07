import { keepPreviousData, useQuery } from '@tanstack/react-query'
import { api, unwrap } from '@/api/client'
import { keys } from '@/api/queryKeys'
import type { StatisticsFilters } from '@/api/statModels'
import { toPlayerRow } from './playerRows'

export async function fetchPlayerRows(filters: StatisticsFilters) {
    return unwrap(
        await api.GET('/api/statistics/players', { params: { query: filters } }),
    ).map(toPlayerRow)
}

export function usePlayerStatistics(filters: StatisticsFilters) {
    return useQuery({
        queryKey: keys.playerStatistics(filters),
        queryFn: () => fetchPlayerRows(filters),
        // Przy zmianie filtra zostaje stara tabela, dopóki nie przyjdą nowe dane.
        placeholderData: keepPreviousData,
    })
}