import { useQuery } from '@tanstack/react-query'
import { api, unwrap } from '@/api/client'
import { keys } from '@/api/queryKeys'

export type PlayerBio = {
    birthDate: string | null
    heightCm: number | null
    shirtNumber: number | null
}

/** Dane osobowe zawodnika; numer i wzrost zależą od turnieju i reprezentacji. */
export function usePlayerBio(playerId: number, tournamentId?: number, teamId?: number) {
    return useQuery({
        queryKey: keys.playerBio(playerId, tournamentId, teamId),
        queryFn: async (): Promise<PlayerBio> => {
            const dto = unwrap(
                await api.GET('/api/statistics/players/{playerId}/bio', {
                    params: { path: { playerId }, query: { tournamentId, teamId } },
                }),
            )

            return {
                birthDate: dto.birthDate ?? null,
                heightCm: dto.heightCm ?? null,
                shirtNumber: dto.shirtNumber ?? null,
            }
        },
        enabled: Number.isSafeInteger(playerId) && playerId > 0,
    })
}