import { paths } from '@/utils/paths'
import { Link, useSearchParams } from 'react-router-dom'
import { Flag } from '@/components/ui/Flag'
import { Empty, ErrorBox, Loading } from '@/components/ui/Status'
import { formatInt } from '@/utils/format'
import { AddToCompare } from './AddToCompare'
import { CompareCharts } from './CompareCharts'
import { CompareTable } from './CompareTable'
import { useCompare } from './compareContext'
import type { Entry } from './compareMetrics'
import { isScopeValid, scopeFromParams, scopeToParams } from './scope'
import { ScopePicker } from './ScopePicker'
import { useCompareData } from './useCompareData'
import { useStoredGender } from '@/app/genderContext'
import { newestFirst } from '@/features/tournaments/catalog'
import { useTournamentCatalog } from '@/features/tournaments/useTournamentCatalog'

function EntryCard({ entry, onRemove }: { entry: Entry; onRemove: () => void }) {
    const { item, found, matches, totals, team } = entry

    const facts: [string, string][] = !found
        ? []
        : [
            ['Mecze', formatInt(matches)],
            ...(team
                ? ([['Bilans', `${team.wins}–${team.losses}`]] as [string, string][])
                : []),
            ['Punkty', formatInt(totals.points)],
        ]

    return (
        <li
            className="rounded-lg border-2 bg-white p-4"
            style={{ borderColor: entry.color }}
        >
            <div className="flex items-start gap-2">
                <div className="min-w-0 flex-1">
                    <p className="flex items-center gap-2 font-semibold">
                        <Flag countryCode={item.countryCode} />
                        <span className="truncate">{item.name}</span>
                    </p>
                    {item.subtitle && <p className="text-sm text-slate-500">{item.subtitle}</p>}
                </div>
                <button
                    type="button"
                    onClick={onRemove}
                    aria-label={`Usuń z porównania: ${item.name}`}
                    title="Usuń z porównania"
                    className="rounded px-2 py-1 text-slate-500 hover:bg-slate-100 hover:text-slate-900"
                >
                    ✕
                </button>
            </div>

            {found ? (
                <dl className="mt-3 flex flex-wrap gap-x-6 gap-y-1 text-sm">
                    {facts.map(([label, value]) => (
                        <div key={label}>
                            <dt className="inline text-slate-600">{label}: </dt>
                            <dd className="inline font-bold tabular-nums">{value}</dd>
                        </div>
                    ))}
                </dl>
            ) : (
                <p className="mt-3 text-sm text-slate-500">Brak statystyk w tym zakresie.</p>
            )}
        </li>
    )
}

export function ComparePage() {
    const { items, kind, hint, remove, clear } = useCompare()
    const [params, setParams] = useSearchParams()

    const { gender } = useStoredGender()
    const catalog = useTournamentCatalog()

    const tournaments = (catalog.data ?? [])
        .filter((tournament) => tournament.gender === gender)
        .sort(newestFirst)

    const requestedScope = scopeFromParams(params, hint)
    const selectedTournament = requestedScope.type === 'tournament'
        ? tournaments.find((tournament) => tournament.id === requestedScope.tournamentId)
        ?? tournaments[0]
        : undefined

    const scope = requestedScope.type === 'tournament' && selectedTournament
        ? { ...requestedScope, tournamentId: selectedTournament.id }
        : requestedScope

    const valid = isScopeValid(scope)
        && (scope.type !== 'tournament' || selectedTournament !== undefined)

    const { entries, isPending, error } = useCompareData(items, scope, valid)

    const withData = entries.filter((entry) => entry.found)

    return (
        <div className="space-y-6">
            <div className="flex flex-wrap items-center justify-between gap-3">
                <h1 className="text-2xl font-bold">Porównanie</h1>
                {items.length > 0 && (
                    <button
                        type="button"
                        onClick={clear}
                        className="rounded border border-slate-300 px-3 py-2 text-sm hover:bg-slate-100"
                    >
                        Wyczyść porównanie
                    </button>
                )}
            </div>

            {scope.type === 'match' && (
                <Link
                    to={paths.match(scope.matchId)}
                    className="inline-block text-sm font-semibold text-blue-700 hover:underline"
                >
                    ← Wróć do meczu
                </Link>
            )}

            <ScopePicker
                scope={scope}
                tournaments={tournaments}
                emptyTournamentLabel={
                    catalog.isPending
                        ? 'Ładowanie turniejów…'
                        : catalog.isError
                            ? 'Nie udało się pobrać turniejów'
                            : 'Brak turniejów dla wybranej płci'
                }
                onChange={(next) => setParams(scopeToParams(next), { replace: true })}
            />

            {items.length > 0 && (
                <ul className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
                    {entries.map((entry) => (
                        <EntryCard
                            key={`${entry.item.kind}:${entry.item.id}`}
                            entry={entry}
                            onRemove={() => remove(entry.item)}
                        />
                    ))}
                </ul>
            )}

            <AddToCompare key={gender} />

            {items.length === 0 ? (
                <Empty>
                    Wyszukaj powyżej albo kliknij gwiazdkę przy zawodniku lub reprezentacji.
                </Empty>
            ) : !valid ? null : error ? (
                <ErrorBox error={error} />
            ) : isPending ? (
                <Loading />
            ) : items.length < 2 ? (
                <Empty>Dodaj jeszcze co najmniej jedną pozycję, aby porównać.</Empty>
            ) : withData.length < 1 ? (
                <Empty>Żadna z wybranych pozycji nie ma statystyk w tym zakresie.</Empty>
            ) : (
                <>
                    <CompareCharts entries={entries} />
                    <CompareTable entries={entries} isTeam={kind === 'team'} />
                </>
            )}
        </div>
    )
}