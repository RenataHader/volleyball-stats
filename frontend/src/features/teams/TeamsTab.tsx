import { teamCompareItem } from '@/features/compare/compareItems'
import { useTournamentId } from '@/features/tournaments/useTournamentId'
import { paths } from '@/utils/paths'
import { Link } from 'react-router-dom'
import { Flag } from '@/components/ui/Flag'
import { Empty, ErrorBox, Loading } from '@/components/ui/Status'
import { StarButton } from '@/features/compare/StarButton'
import { genderButtonLabel } from '@/utils/labels'
import { useTeamStatistics } from './useTeamStatistics'

export function TeamsTab() {
    const tournamentId = useTournamentId()
    const { data, isPending, isPlaceholderData, isError, error } =
        useTeamStatistics({ tournamentId })

    if (isPending || isPlaceholderData) return <Loading />
    if (isError) return <ErrorBox error={error} />
    if (data.length === 0) return <Empty>Brak reprezentacji w tym widoku.</Empty>

    const teams = [...data].sort((a, b) => a.name.localeCompare(b.name, 'pl'))

    return (
        <ul className="divide-y divide-slate-200 card">
            {teams.map((team) => (
                <li key={team.id} className="flex items-center gap-1 pl-2 pr-3 hover:bg-slate-50">
                    <StarButton
                        item={teamCompareItem(
                            team.id, team.name, team.countryCode,
                            team.gender ? genderButtonLabel[team.gender] : '',
                        )}
                        hint={{ tournamentId }}
                    />

                    <Link
                        to={paths.team(team.id, tournamentId)}
                        className="flex flex-1 items-center gap-3 p-3 font-semibold"
                    >
                        <Flag countryCode={team.countryCode} />
                        {team.name}
                    </Link>
                </li>
            ))}
        </ul>
    )
}