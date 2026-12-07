import { playerCompareItem, teamCompareItem } from '@/features/compare/compareItems'
import { personName } from '@/utils/format'
import { paths } from '@/utils/paths'
import { useState } from 'react'
import { Link, useParams, useSearchParams } from 'react-router-dom'
import { ApiError } from '@/api/client'
import { Flag } from '@/components/ui/Flag'
import { Empty, ErrorBox, Loading } from '@/components/ui/Status'
import { StarButton } from '@/features/compare/StarButton'
import { useTournamentCatalog } from '@/features/tournaments/useTournamentCatalog'
import { formatStat, teamMatchStatDefs } from '@/features/stats/statDefs'
import { formatDateTime } from '@/utils/format'
import { parseId } from '@/utils/ids'
import { genderButtonLabel, positionLabel, type Gender } from '@/utils/labels'
import { PlayerMatchDialog } from './PlayerMatchDialog'
import { toPlayerLine, toTeamLine, withCaptains, type PlayerLine, type TeamLine } from './statLines'
import { useMatchStatistics } from './useMatchStatistics'
import { useSetStatistics } from './useSetStatistics'

const scopeButtonClass =
    'rounded-md border border-transparent bg-slate-100 px-3 py-2 text-sm ' +
    'hover:bg-slate-200 aria-pressed:border-orange-400 aria-pressed:bg-orange-50'

export function MatchPage() {
    const matchId = parseId(useParams().id)

    if (matchId === undefined) {
        return <Empty>Nieprawidłowy identyfikator meczu.</Empty>
    }

    return <MatchContent key={matchId} matchId={matchId} />
}

function MatchContent({ matchId }: { matchId: number }) {
    const [searchParams, setSearchParams] = useSearchParams()
    const { data: catalog } = useTournamentCatalog()
    const { data, isPending, isError, error } = useMatchStatistics(matchId)

    const sets = (data?.match?.sets ?? []).flatMap((set) =>
        set.setNumber != null && set.setNumber > 0
            ? [{ ...set, setNumber: set.setNumber }]
            : [],
    )

    const requestedSet = Number(searchParams.get('set'))
    const selectedSet = sets.find((set) => set.setNumber === requestedSet)
    const setNumber = selectedSet?.setNumber ?? null
    const setQuery = useSetStatistics(matchId, setNumber)

    function changeScope(nextSet: number | null) {
        const next = new URLSearchParams(searchParams)

        if (nextSet === null) {
            next.delete('set')
        } else {
            next.set('set', String(nextSet))
        }

        setSearchParams(next)
    }

    if (isPending) return <Loading />

    if (isError) {
        return error instanceof ApiError && error.status === 404
            ? <Empty>Nie znaleziono meczu.</Empty>
            : <ErrorBox error={error} />
    }

    const match = data.match
    if (!match) return <Empty>Brak danych meczu.</Empty>

    const tournamentId = match.tournamentId
    const gender = catalog?.find((item) => item.id === tournamentId)?.gender ?? null

    const team1 = match.team1
    const team2 = match.team2
    const team1Name = team1?.name ?? 'Drużyna 1'
    const team2Name = team2?.name ?? 'Drużyna 2'

    const date = match.matchDate ? new Date(match.matchDate) : null
    const dateLabel = formatDateTime(date)
    const matchInfo = [dateLabel, match.city, match.venue].filter(Boolean).join(' · ')

    const matchPlayers = (data.players ?? []).map(toPlayerLine)
    const teamRows = (setNumber === null ? data.teams : setQuery.data?.teams ?? []) ?? []
    const playerRows = setNumber === null
        ? matchPlayers
        : withCaptains((setQuery.data?.players ?? []).map(toPlayerLine), matchPlayers)
    const teamLines = teamRows.map(toTeamLine)

    const teams = [
        { side: team1, name: team1Name },
        { side: team2, name: team2Name },
    ].map(({ side, name }) => {
        const teamId = side?.tournamentTeamId
        const stats = teamId == null
            ? undefined
            : teamLines.find((row) => row.tournamentTeamId === teamId)
        const players = teamId == null
            ? []
            : playerRows.filter(
                (player) => player.tournamentTeamId === teamId && player.playerId > 0,
            )

        return { side, name, stats, players }
    })

    const [first, second] = teams
    const statsFeedback = setNumber === null || setQuery.data
        ? null
        : setQuery.isError
            ? <ErrorBox error={setQuery.error} />
            : <Loading />

    return (
        <div className="space-y-6">
            {tournamentId != null && (
                <Link
                    to={paths.tournamentTab(tournamentId)}
                    className="text-sm font-semibold text-blue-700 hover:underline"
                >
                    ← Wróć
                </Link>
            )}

            <header className="card px-4 py-6 text-center sm:px-8">
                {matchInfo && <p className="mt-4 text-sm text-slate-600">{matchInfo}</p>}

                <h1 className="sr-only">{team1Name} – {team2Name}</h1>

                <div className="mx-auto grid max-w-2xl grid-cols-[minmax(0,1fr)_auto_minmax(0,1fr)] items-center gap-3 sm:gap-8">
                    <div className="flex flex-col items-center gap-2">
                        <Flag countryCode={team1?.countryCode} />
                        <span className="break-words text-sm font-semibold sm:text-lg">
                            {team1Name}
                        </span>
                    </div>

                    <div className="whitespace-nowrap text-3xl font-bold tabular-nums sm:text-5xl">
                        {team1?.setsWon ?? '–'} : {team2?.setsWon ?? '–'}
                    </div>

                    <div className="flex flex-col items-center gap-2">
                        <Flag countryCode={team2?.countryCode} />
                        <span className="break-words text-sm font-semibold sm:text-lg">
                            {team2Name}
                        </span>
                    </div>
                </div>

                {sets.length > 0 && (
                    <div
                        role="group"
                        aria-label="Zakres statystyk meczu"
                        className="mt-5 flex flex-wrap justify-center gap-2"
                    >
                        <button
                            type="button"
                            aria-pressed={setNumber === null}
                            onClick={() => changeScope(null)}
                            className={`${scopeButtonClass} font-semibold`}
                        >
                            Cały mecz
                        </button>

                        {sets.map((set) => (
                            <button
                                key={set.setNumber}
                                type="button"
                                aria-pressed={setNumber === set.setNumber}
                                onClick={() => changeScope(set.setNumber)}
                                className={scopeButtonClass}
                            >
                                <span className="mr-2">Set {set.setNumber}</span>
                                <span className="font-semibold tabular-nums">
                                    {set.team1Points ?? '–'}:{set.team2Points ?? '–'}
                                </span>
                            </button>
                        ))}
                    </div>
                )}
            </header>

            {statsFeedback ?? (
                <div key={setNumber ?? 'match'} className="space-y-6">
                    <TeamComparison first={first} second={second} setNumber={setNumber} />

                    <section>
                        <h2 className="mb-4 text-center text-lg font-bold">
                            {setNumber === null
                                ? 'Zawodnicy ze statystykami'
                                : `Zawodnicy ze statystykami · Set ${setNumber}`}
                        </h2>

                        <div className="grid items-start gap-4 md:grid-cols-2">
                            {teams.map((team, index) => (
                                <section
                                    key={index}
                                    className="min-w-0 overflow-hidden card"
                                >
                                    <h3 className="flex items-center justify-center gap-2 border-b border-slate-200 bg-slate-100 px-4 py-2 text-center font-semibold">
                                        {team.name}
                                        {team.side?.teamId != null && (
                                            <StarButton
                                                item={teamCompareItem(
                                                    team.side.teamId, team.name, team.side.countryCode ?? null,
                                                    gender ? genderButtonLabel[gender] : '',
                                                )}
                                                hint={{ matchId, tournamentId: tournamentId ?? undefined }}
                                            />
                                        )}
                                    </h3>

                                    {team.players.length === 0 ? (
                                        <Empty>
                                            {setNumber === null
                                                ? 'Brak statystyk zawodników tej reprezentacji.'
                                                : 'Brak statystyk zawodników tej reprezentacji w tym secie.'}
                                        </Empty>
                                    ) : (
                                        <ul className="divide-y divide-slate-200 [&>li:nth-child(even)]:bg-slate-50">
                                            {team.players.map((player) => (
                                                <PlayerMatchRow
                                                    key={`${player.tournamentTeamId}:${player.playerId}`}
                                                    player={player}
                                                    teamId={team.side?.teamId ?? null}
                                                    teamName={team.name}
                                                    countryCode={team.side?.countryCode ?? null}
                                                    matchId={matchId}
                                                    tournamentId={tournamentId ?? null}
                                                    matchDate={date}
                                                    gender={gender}
                                                    setNumber={setNumber}
                                                />
                                            ))}
                                        </ul>
                                    )}
                                </section>
                            ))}
                        </div>
                    </section>
                </div>
            )}
        </div>
    )
}

function TeamComparison({
                            first,
                            second,
                            setNumber,
                        }: {
    first: { name: string; stats?: TeamLine }
    second: { name: string; stats?: TeamLine }
    setNumber: number | null
}) {
    const show = (def: (typeof teamMatchStatDefs)[number], stats?: TeamLine) =>
        stats ? formatStat(def, stats) : '–'

    const rows = [
        ...teamMatchStatDefs.map((def) => ({
            label: def.label,
            left: show(def, first.stats),
            right: show(def, second.stats),
        })),
        {
            label: 'Punkty po błędach przeciwnika',
            left: first.stats?.opponentErrorPoints ?? '–',
            right: second.stats?.opponentErrorPoints ?? '–',
        },
    ]

    return (
        <section className="overflow-hidden card">
            <h2 className="border-b border-slate-200 px-4 py-3 text-center font-bold">
                {setNumber === null ? 'Statystyki drużyn' : `Statystyki drużyn · Set ${setNumber}`}
            </h2>

            {!first.stats && !second.stats ? (
                <Empty>
                    {setNumber === null
                        ? 'Brak statystyk drużyn dla tego meczu.'
                        : 'Brak statystyk drużyn dla tego seta.'}
                </Empty>
            ) : (
                <table className="w-full table-fixed text-center text-sm">
                    <thead className="bg-slate-100 text-slate-700">
                    <tr>
                        <th scope="col" className="w-1/4 break-words px-2 py-3">{first.name}</th>
                        <th scope="col" className="w-1/2 px-2 py-3">
                            <span className="sr-only">Statystyka</span>
                        </th>
                        <th scope="col" className="w-1/4 break-words px-2 py-3">{second.name}</th>
                    </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-200">
                    {rows.map(({ label, left, right }) => (
                        <tr key={label} className="even:bg-slate-50">
                            <td className="px-2 py-3 font-bold tabular-nums">{left}</td>
                            <th scope="row" className="px-2 py-3 font-bold text-slate-700">
                                {label}
                            </th>
                            <td className="px-2 py-3 font-bold tabular-nums">{right}</td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            )}
        </section>
    )
}

function PlayerMatchRow({
                            player,
                            teamId,
                            teamName,
                            countryCode,
                            matchId,
                            tournamentId,
                            matchDate,
                            gender,
                            setNumber,
                        }: {
    player: PlayerLine
    teamId: number | null
    teamName: string
    countryCode: string | null
    matchId: number
    tournamentId: number | null
    matchDate: Date | null
    gender: Gender | null
    setNumber: number | null
}) {
    const [open, setOpen] = useState(false)
    const name = personName(player) || 'Zawodnik'
    return (
        <li onClick={() => setOpen(true)} className="cursor-pointer hover:bg-blue-50">
            <div className="flex items-center gap-3 px-4 py-2 text-sm">
                <StarButton
                    item={playerCompareItem(player.playerId, name, countryCode, teamName)}
                    hint={{ matchId, tournamentId: tournamentId ?? undefined }}
                />

                <span className="w-8 shrink-0 text-slate-500">#{player.shirtNumber ?? '–'}</span>


                <span className="font-semibold">{name}</span>


                {player.captain && (
                    <span className="rounded bg-amber-100 px-2 py-0.5 text-xs font-medium">
                        Kapitan
                    </span>
                )}

                <button
                    type="button"
                    aria-haspopup="dialog"
                    aria-label={`Pokaż statystyki — ${name}`}
                    onClick={(event) => {
                        event.stopPropagation()
                        setOpen(true)
                    }}
                    className="ml-auto rounded px-2 py-1 text-left text-slate-600 hover:bg-slate-100"
                >
                    {positionLabel(player.position, gender)}
                </button>
            </div>

            {open && (
                <PlayerMatchDialog
                    player={player}
                    teamId={teamId}
                    teamName={teamName}
                    countryCode={countryCode}
                    matchId={matchId}
                    tournamentId={tournamentId}
                    matchDate={matchDate}
                    gender={gender}
                    setNumber={setNumber}
                    onClose={() => setOpen(false)}
                />
            )}
        </li>
    )
}