import { teamCompareItem } from '@/features/compare/compareItems'
import { paths } from '@/utils/paths'
import { Link, useParams, useSearchParams } from 'react-router-dom'
import { Flag } from '@/components/ui/Flag'
import { Empty, ErrorBox, Loading } from '@/components/ui/Status'
import { StarButton } from '@/features/compare/StarButton'
import { MatchRow } from '@/features/matches/MatchRow'
import { groupByDay } from '@/features/matches/matchRows'
import { useTournamentMatches } from '@/features/matches/useTournamentMatches'
import { usePlayerStatistics } from '@/features/players/usePlayerStatistics'
import { useTournamentCatalog } from '@/features/tournaments/useTournamentCatalog'
import { formatPercent } from '@/utils/format'
import { parseId } from '@/utils/ids'
import { positionLabel } from '@/utils/labels'
import { useTeamStatistics } from './useTeamStatistics'

export function TeamPage() {
    const { id } = useParams()
    const [params] = useSearchParams()
    const teamId = parseId(id)
    const tournamentId = parseId(params.get('tournamentId'))

    if (teamId === undefined || tournamentId === undefined) {
        return <Empty>Otwórz reprezentację z listy drużyn turnieju.</Empty>
    }

    return <TeamProfile teamId={teamId} tournamentId={tournamentId} />
}

function TeamProfile({ teamId, tournamentId }: { teamId: number; tournamentId: number }) {
    // Backend zwraca tylko tę reprezentację, zamiast wszystkich drużyn turnieju.
    const teams = useTeamStatistics({ tournamentId, teamId })
    const players = usePlayerStatistics({ tournamentId, teamId })
    const matches = useTournamentMatches(tournamentId)
    const { data: catalog } = useTournamentCatalog()

    if (
        teams.isPending || teams.isPlaceholderData || matches.isPending ||
        players.isPending || players.isPlaceholderData
    ) {
        return <Loading />
    }

    if (teams.isError) return <ErrorBox error={teams.error} />
    if (players.isError) return <ErrorBox error={players.error} />
    if (matches.isError) return <ErrorBox error={matches.error} />

    const team = teams.data.find((item) => item.id === teamId)
    if (!team) return <Empty>Brak danych reprezentacji w tym turnieju.</Empty>

    const tournament = catalog?.find((item) => item.id === tournamentId)

    const teamMatches = matches.data
        .filter((match) => match.team1.teamId === teamId || match.team2.teamId === teamId)
        .sort((a, b) =>
            (b.date?.getTime() ?? -Infinity) - (a.date?.getTime() ?? -Infinity) ||
            b.id - a.id,
        )
    const { wins, losses, setsWon, setsLost } = team
    const decided = wins + losses

    const balance = [
        ['Mecze rozstrzygnięte', decided],
        ['Zwycięstwa', wins],
        ['Porażki', losses],
        ['Procent zwycięstw', formatPercent(decided > 0 ? wins / decided : null)],
        ['Bilans setów', `${setsWon}:${setsLost}`],
    ] as const

    return (
        <div className="space-y-6">
            <Link
                to={paths.tournamentTab(tournamentId, 'teams')}
                className="text-sm text-blue-700 hover:underline"
            >
                ← Wróć do drużyn
            </Link>

            <header className="card p-4">
                <div className="flex items-center gap-3">
                    <Flag countryCode={team.countryCode} />
                    <h1 className="text-2xl font-bold">{team.name}</h1>
                    <StarButton
                        item={teamCompareItem(
                            team.id, team.name, team.countryCode, tournament?.name ?? '',
                        )}
                        hint={{ tournamentId }}
                    />
                </div>

                {tournament && (
                    <p className="mt-2 text-sm text-slate-600">{tournament.name}</p>
                )}
            </header>

            <section className="card p-4">
                <h2 className="mb-3 font-bold">Bilans turniejowy</h2>
                <dl className="grid grid-cols-2 gap-3 sm:grid-cols-3">
                    {balance.map(([label, value]) => (
                        <div key={label} className="rounded bg-slate-50 p-3">
                            <dt className="text-sm text-slate-600">{label}</dt>
                            <dd className="text-lg font-bold tabular-nums">{value}</dd>
                        </div>
                    ))}
                </dl>
            </section>

            <section className="space-y-3">
                <h2 className="font-bold">Mecze reprezentacji</h2>
                {teamMatches.length === 0 ? (
                    <Empty>Brak meczów w tej edycji.</Empty>
                ) : (
                    groupByDay(teamMatches).map((group) => (
                        <div
                            key={group.label}
                            className="overflow-hidden rounded-lg border border-slate-200"
                        >
                            <h3 className="bg-slate-100 px-4 py-2 text-sm font-semibold">
                                {group.label}
                            </h3>
                            {group.rows.map((match) => (
                                <MatchRow key={match.id} match={match} />
                            ))}
                        </div>
                    ))
                )}
            </section>

            <section className="card">
                <h2 className="p-4 font-bold">Zawodnicy ze statystykami</h2>

                {players.data.length === 0 ? (
                    <Empty>Brak statystyk zawodników w tej edycji.</Empty>
                ) : (
                    <ul className="divide-y divide-slate-200">
                        {players.data.map((player) => (
                            <li
                                key={player.key}
                                className="flex flex-wrap justify-between gap-2 px-4 py-3 even:bg-slate-50"
                            >
                                <Link
                                    to={paths.player(player.playerId, { tournamentId })}
                                    className="font-medium text-blue-700 hover:underline"
                                >
                                    {player.name} {player.surname}
                                </Link>

                                <span className="text-sm text-slate-600">
                                    {positionLabel(player.position, tournament?.gender ?? null)}
                                </span>
                            </li>
                        ))}
                    </ul>
                )}
            </section>
        </div>
    )
}