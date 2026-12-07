import { parseId } from '@/utils/ids'
import { useMatch } from 'react-router-dom'
import { useMatchStatistics } from '@/features/matches/useMatchStatistics'
import { useTournamentCatalog } from './useTournamentCatalog'

export function useCurrentTournament() {
    const tournamentRoute = useMatch('/tournaments/:id/*')
    const matchRoute = useMatch('/matches/:id')

    const { data: catalog } = useTournamentCatalog()
    const { data: matchStatistics } = useMatchStatistics(
        parseId(matchRoute?.params.id),
    )

    const tournamentId = tournamentRoute
        ? parseId(tournamentRoute.params.id)
        : matchStatistics?.match?.tournamentId

    return catalog?.find((tournament) => tournament.id === tournamentId)
}