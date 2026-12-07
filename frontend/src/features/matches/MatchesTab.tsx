import { useTournamentId } from '@/features/tournaments/useTournamentId'
import { useState } from 'react'
import { Empty, ErrorBox, Loading } from '@/components/ui/Status'
import { MatchRow } from './MatchRow'
import { groupByDay } from './matchRows'
import { useTournamentMatches } from './useTournamentMatches'

export function MatchesTab() {
    const { data, isPending, error } = useTournamentMatches(useTournamentId())
    const [team, setTeam] = useState('')

    if (isPending) return <Loading />
    if (error) return <ErrorBox error={error} />

    const teams = [
        ...new Set(data.flatMap((m) => [m.team1.name, m.team2.name])),
    ].sort((a, b) => a.localeCompare(b))

    const filtered = team
        ? data.filter((m) => m.team1.name === team || m.team2.name === team)
        : data

    const groups = groupByDay(filtered)

    return (
        <div>
            <div className="mb-4 flex md:justify-end">
                <select
                    value={team}
                    onChange={(e) => setTeam(e.target.value)}
                    className="w-full rounded border border-slate-300 bg-white px-3 py-2 text-sm md:w-auto"
                >
                    <option value="">Wszystkie reprezentacje</option>
                    {teams.map((name) => (
                        <option key={name} value={name}>
                            {name}
                        </option>
                    ))}
                </select>
            </div>

            {groups.length === 0 ? (
                <Empty>Brak meczów.</Empty>
            ) : (
                groups.map((group) => (
                    <section
                        key={group.label}
                        className="mb-4 overflow-hidden rounded border border-slate-200"
                    >
                        <h3 className="bg-slate-200 px-4 py-2 text-sm font-semibold">
                            {group.label}
                        </h3>
                        {group.rows.map((match) => (
                            <MatchRow key={match.id} match={match} />
                        ))}
                    </section>
                ))
            )}
        </div>
    )
}