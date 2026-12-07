import { useQuery } from '@tanstack/react-query'
import { api, unwrap } from '@/api/client'
import { keys } from '@/api/queryKeys'
import { toMatchRow } from './matchRows'

export function useTournamentMatches(tournamentId: number) {
    return useQuery({
        queryKey: keys.tournamentMatches(tournamentId),
        queryFn: async () => {
            const data = unwrap(
                await api.GET('/api/tournaments/{tournamentId}/matches', {
                    params: { path: { tournamentId } },
                }),
            )
            return data.map(toMatchRow)
        },
        enabled: Number.isFinite(tournamentId) && tournamentId > 0,
    })
}