import { playerCompareItem } from '@/features/compare/compareItems'
import { personName } from '@/utils/format'
import { useTournamentId } from '@/features/tournaments/useTournamentId'
import { paths } from '@/utils/paths'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { Flag } from '@/components/ui/Flag'
import { Empty, ErrorBox, Loading } from '@/components/ui/Status'
import { StarButton } from '@/features/compare/StarButton'
import { useCurrentTournament } from '@/features/tournaments/useCurrentTournament'
import { positionLabel, positionOrder } from '@/utils/labels'
import { normalizeText } from '@/utils/text'
import { usePlayerStatistics } from './usePlayerStatistics'

const fieldClass = 'w-full rounded border border-slate-300 bg-white px-3 py-2'

export function PlayersTab() {
    const tournamentId = useTournamentId()
    const navigate = useNavigate()
    const [searchParams, setSearchParams] = useSearchParams()
    const gender = useCurrentTournament()?.gender ?? null

    const { data, isPending, isPlaceholderData, isError, error } =
        usePlayerStatistics({ tournamentId })

    const search = searchParams.get('q') ?? ''
    const team = searchParams.get('team') ?? ''
    const position = searchParams.get('position') ?? ''

    function setFilter(key: 'q' | 'team' | 'position', value: string) {
        setSearchParams((current) => {
            const next = new URLSearchParams(current)

            if (value) {
                next.set(key, value)
            } else {
                next.delete(key)
            }

            return next
        }, { replace: true })
    }

    if (isPending || isPlaceholderData) return <Loading />
    if (isError) return <ErrorBox error={error} />

    const teams = [...new Set(data.map((player) => player.teamName))]
        .sort((a, b) => a.localeCompare(b, 'pl'))

    const positions = positionOrder.filter((item) =>
        data.some((player) => player.position === item),
    )

    const query = normalizeText(search.trim())

    const players = data
        .filter((player) => {
            const name = normalizeText(personName(player))
            return name.includes(query) &&
                (!team || player.teamName === team) &&
                (!position || player.position === position)
        })
        .sort((a, b) =>
            a.surname.localeCompare(b.surname, 'pl') ||
            a.name.localeCompare(b.name, 'pl'),
        )

    return (
        <div className="space-y-4">
            <div className="grid gap-3 sm:grid-cols-3">
                <input
                    type="search"
                    aria-label="Szukaj zawodnika"
                    placeholder="Szukaj po imieniu lub nazwisku…"
                    value={search}
                    onChange={(event) => setFilter('q', event.target.value)}
                    className={fieldClass}
                />

                <select
                    aria-label="Reprezentacja"
                    value={team}
                    onChange={(event) => setFilter('team', event.target.value)}
                    className={fieldClass}
                >
                    <option value="">Wszystkie reprezentacje</option>
                    {team && !teams.includes(team) && (
                        <option value={team}>{team} — brak w tej edycji</option>
                    )}
                    {teams.map((name) => (
                        <option key={name} value={name}>{name}</option>
                    ))}
                </select>

                <select
                    aria-label="Pozycja"
                    value={position}
                    onChange={(event) => setFilter('position', event.target.value)}
                    className={fieldClass}
                >
                    <option value="">Wszystkie pozycje</option>
                    {position && !positions.some((item) => item === position) && (
                        <option value={position}>Wybrana pozycja — brak w tej edycji</option>
                    )}
                    {positions.map((item) => (
                        <option key={item} value={item}>{positionLabel(item, gender)}</option>
                    ))}
                </select>
            </div>

            {players.length === 0 ? (
                <Empty>Brak zawodników spełniających kryteria.</Empty>
            ) : (
                <div className="overflow-x-auto card">
                    <table className="w-full min-w-[36rem] whitespace-nowrap text-left text-sm">
                        <caption className="sr-only">Zawodnicy w turnieju</caption>

                        <thead className="border-b border-slate-200 bg-slate-100 text-slate-700">
                        <tr>
                            <th scope="col" className="w-12 px-2 py-3">
                                <span className="sr-only">Porównaj</span>
                            </th>
                            <th scope="col" className="w-1/2 px-4 py-3">Imię i nazwisko</th>
                            <th scope="col" className="w-1/4 px-4 py-3">Kraj</th>
                            <th scope="col" className="w-1/4 px-4 py-3">Pozycja</th>
                        </tr>
                        </thead>

                        <tbody className="divide-y divide-slate-200">
                        {players.map((player) => {
                            const name = personName(player)
                            const profileUrl = paths.player(player.playerId, { tournamentId })

                            return (
                                <tr
                                    key={player.key}
                                    onClick={() => navigate(profileUrl)}
                                    className="cursor-pointer even:bg-slate-50 hover:bg-blue-50 focus-within:bg-blue-50"
                                >
                                    <td className="px-2 py-1">
                                        <StarButton
                                            item={playerCompareItem(
                                                player.playerId, name, player.countryCode, player.teamName,
                                            )}
                                            hint={{ tournamentId }}
                                        />
                                    </td>

                                    <th scope="row" className="px-4 py-3 font-semibold">
                                        <Link
                                            to={profileUrl}
                                            onClick={(event) => event.stopPropagation()}
                                            className="text-slate-900 hover:text-blue-700 hover:underline focus-visible:underline"
                                        >
                                            {name}
                                        </Link>
                                    </th>

                                    <td className="px-4 py-3">
                                            <span className="inline-flex items-center gap-2">
                                                <Flag countryCode={player.countryCode} />
                                                {player.teamName}
                                            </span>
                                    </td>

                                    <td className="px-4 py-3 text-slate-600">
                                        {positionLabel(player.position, gender)}
                                    </td>
                                </tr>
                            )
                        })}
                        </tbody>
                    </table>
                </div>
            )}
        </div>
    )
}