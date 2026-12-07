import { skipToken, useQuery } from '@tanstack/react-query'
import { api, unwrap } from '@/api/client'
import { keys } from '@/api/queryKeys'

/** matchId === undefined oznacza adres bez poprawnego id: zapytanie nie jest wysyłane. */
export function useMatchStatistics(matchId: number | undefined) {
    return useQuery({
        queryKey: keys.matchStatistics(matchId),
        queryFn: matchId === undefined
            ? skipToken
            : async () =>
                unwrap(
                    await api.GET('/api/matches/{matchId}/statistics', {
                        params: { path: { matchId } },
                    }),
                ),
    })
}
