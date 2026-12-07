import { personName } from '@/utils/format'
import { paths } from '@/utils/paths'
import { Link, useParams, useSearchParams } from 'react-router-dom'
import { Empty, ErrorBox, Loading } from '@/components/ui/Status'
import { toPlayerLine } from '@/features/matches/statLines'
import { useMatchStatistics } from '@/features/matches/useMatchStatistics'
import { useTournamentCatalog } from '@/features/tournaments/useTournamentCatalog'
import { formatDate } from '@/utils/format'
import { parseId } from '@/utils/ids'
import { positionLabel, type Gender } from '@/utils/labels'
import { PlayerMatchBreakdown } from './PlayerMatchBreakdown'
import { PlayerProfileCard } from './PlayerProfileCard'
import { PlayerStatsGrid } from './PlayerStatsGrid'
import { usePlayerStatistics } from './usePlayerStatistics'
import { competitionLabels } from '@/features/tournaments/competition'

const tabClass = 'rounded-md border px-3 py-2 text-sm font-semibold'

export function PlayerPage() {
    const { id } = useParams()
    const [params, setParams] = useSearchParams()
    const playerId = parseId(id)
    const tournamentId = parseId(params.get('tournamentId'))
    const matchId = parseId(params.get('matchId'))
    const setNumber = parseId(params.get('set'))

    if (playerId === undefined) {
        return <Empty>Nieprawidłowy identyfikator zawodnika.</Empty>
    }

    if (tournamentId === undefined && matchId === undefined) {
        return <Empty>Otwórz profil z listy zawodników turnieju lub z meczu.</Empty>
    }

    const showMatch = matchId !== undefined &&
        (params.get('view') !== 'tournament' || tournamentId === undefined)

    function changeView(view: 'match' | 'tournament') {
        const next = new URLSearchParams(params)
        next.set('view', view)
        setParams(next)
    }

    return (
        <div className="space-y-4">
            <div className="flex flex-wrap items-center gap-3">
                {matchId !== undefined && (
                    <Link to={paths.match(matchId, setNumber)}
                          className="text-sm text-blue-700 hover:underline">
                        ← Wróć do meczu
                    </Link>
                )}
                {tournamentId !== undefined && (
                    <Link
                        to={paths.tournamentTab(tournamentId, 'players')}
                        className="text-sm text-blue-700 hover:underline"
                    >
                        ← Wróć do listy zawodników
                    </Link>
                )}
            </div>

            <div className="flex gap-2" role="group" aria-label="Zakres statystyk zawodnika">
                {matchId !== undefined && (
                    <button
                        type="button"
                        aria-pressed={showMatch}
                        onClick={() => changeView('match')}
                        className={`${tabClass} aria-pressed:border-orange-500 aria-pressed:bg-orange-50`}
                    >
                        Ten mecz
                    </button>
                )}
                {tournamentId !== undefined && (
                    <button
                        type="button"
                        aria-pressed={!showMatch}
                        onClick={() => changeView('tournament')}
                        className={`${tabClass} aria-pressed:border-orange-500 aria-pressed:bg-orange-50`}
                    >
                        Cały turniej
                    </button>
                )}
            </div>

            {showMatch && matchId !== undefined ? (
                <MatchPlayerStats playerId={playerId} matchId={matchId} />
            ) : tournamentId !== undefined ? (
                <TournamentPlayerStats playerId={playerId} tournamentId={tournamentId} />
            ) : null}
        </div>
    )
}

function MatchPlayerStats({ playerId, matchId }: { playerId: number; matchId: number }) {
    const { data: catalog } = useTournamentCatalog()
    const { data, isPending, isError, error } = useMatchStatistics(matchId)

    if (isPending) return <Loading />
    if (isError) return <ErrorBox error={error} />

    const match = data.match
    const player = (data.players ?? []).map(toPlayerLine).find((item) => item.playerId === playerId)
    if (!player) return <Empty>Brak danych zawodnika w tym meczu.</Empty>

    const side = [match?.team1, match?.team2]
        .find((item) => item?.tournamentTeamId === player.tournamentTeamId)
    const tournamentId = match?.tournamentId
    const gender: Gender | null =
        catalog?.find((item) => item.id === tournamentId)?.gender ?? null

    const team1Name = match?.team1?.name
    const team2Name = match?.team2?.name
    const matchTitle = team1Name && team2Name ? `${team1Name} – ${team2Name}` : null

    const date = match?.matchDate ? new Date(match.matchDate) : null
    const matchDate = formatDate(date)

    return (
        <PlayerProfileCard
            playerId={playerId}
            tournamentId={tournamentId}
            teamId={side?.teamId}
            name={personName(player)}
            countryCode={side?.countryCode ?? null}
            teamName={side?.name ?? '—'}
            positionText={positionLabel(player.position, gender)}
            shirtNumber={player.shirtNumber}
            ageDate={date}
            hint={{ matchId, tournamentId }}
        >
            <h3 className="mb-2 font-semibold">
                {matchTitle ? `Statystyki meczu · ${matchTitle}` : 'Statystyki z tego meczu'}
                {matchDate && (
                    <span className="ml-2 text-sm font-normal text-slate-600">
                        ({matchDate})
                    </span>
                )}
            </h3>
            <PlayerStatsGrid line={player} />
        </PlayerProfileCard>
    )
}

function TournamentPlayerStats({
                                   playerId,
                                   tournamentId,
                               }: {
    playerId: number
    tournamentId: number
}) {
    const { data: catalog } = useTournamentCatalog()
    const { data, isPending, isPlaceholderData, isError, error } =
        usePlayerStatistics({ tournamentId, playerId })

    if (isPending || isPlaceholderData) return <Loading />
    if (isError) return <ErrorBox error={error} />

    if (data.length === 0) {
        return <Empty>Brak statystyk zawodnika w tym turnieju.</Empty>
    }

    const tournament = catalog?.find((item) => item.id === tournamentId)
    const tournamentTitle = tournament && tournament.competition !== 'OTHER'
        ? [competitionLabels[tournament.competition], tournament.season].filter(Boolean).join(' ')
        : tournament?.name.trim()
    const gender = tournament?.gender ?? null
    const startDate = tournament?.startDate ? new Date(tournament.startDate) : null

    return (
        <div className="space-y-4">
            {data.map((player) => (
                <PlayerProfileCard
                    key={player.key}
                    playerId={player.playerId}
                    tournamentId={tournamentId}
                    teamId={player.teamId ?? undefined}
                    name={personName(player)}
                    countryCode={player.countryCode}
                    teamName={player.teamName}
                    positionText={positionLabel(player.position, gender)}
                    ageDate={startDate}
                    hint={{ tournamentId }}
                >
                    <h3 className="mb-2 font-semibold">
                        {tournamentTitle ? `Statystyki turnieju · ${tournamentTitle}` : 'Statystyki w turnieju'}
                        <span className="ml-2 text-sm font-normal text-slate-600">
                            (mecze: {player.matches})
                        </span>
                    </h3>
                    <PlayerStatsGrid line={player} />

                    {player.teamId !== null && (
                        <div className="mt-6">
                            <PlayerMatchBreakdown
                                playerId={player.playerId}
                                tournamentId={tournamentId}
                                teamId={player.teamId}
                            />
                        </div>
                    )}
                </PlayerProfileCard>
            ))}
        </div>
    )
}