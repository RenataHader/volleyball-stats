import { keepPreviousData, useQuery } from '@tanstack/react-query'
import { api, unwrap } from '@/api/client'
import { keys } from '@/api/queryKeys'
import type { StatisticsFilters } from '@/api/statModels'
import { toTeamRow } from './teamRows'

export async function fetchTeamRows(filters: StatisticsFilters) {
    return unwrap(
        await api.GET('/api/statistics/teams', { params: { query: filters } }),
    ).map(toTeamRow)
}

export function useTeamStatistics(filters: StatisticsFilters) {
    return useQuery({
        queryKey: keys.teamStatistics(filters),
        queryFn: () => fetchTeamRows(filters),
        placeholderData: keepPreviousData,
    })
}