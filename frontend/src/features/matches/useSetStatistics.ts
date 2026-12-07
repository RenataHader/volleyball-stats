import { skipToken, useQuery } from '@tanstack/react-query'
import { api, unwrap } from '@/api/client'
import { keys } from '@/api/queryKeys'

export function useSetStatistics(matchId: number, setNumber: number | null) {
    return useQuery({
        queryKey: keys.setStatistics(matchId, setNumber),
        queryFn: setNumber === null
            ? skipToken
            : async () =>
                unwrap(
                    await api.GET('/api/matches/{matchId}/sets/{setNumber}/statistics', {
                        params: { path: { matchId, setNumber } },
                    }),
                ),
    })
}