import { useQuery } from '@tanstack/react-query'
import { api, unwrap } from '@/api/client'
import { keys } from '@/api/queryKeys'
import { toTournament } from './catalog'

const PAGE_SIZE = 100 // maksimum po stronie backendu

// Pobieramy wszystkie turnieje, strona po stronie, żeby przy większej liczbie nic nie zniknęło.
export function useTournamentCatalog() {
    return useQuery({
        queryKey: keys.tournaments({ size: PAGE_SIZE }),
        queryFn: async () => {
            const tournaments = []

            for (let page = 0, totalPages = 1; page < totalPages; page++) {
                const result = unwrap(
                    await api.GET('/api/tournaments', {
                        params: { query: { page, size: PAGE_SIZE } },
                    }),
                )

                tournaments.push(...(result.content ?? []).map(toTournament))
                totalPages = result.page.totalPages
            }

            return tournaments
        },
        staleTime: 5 * 60_000,
    })
}
