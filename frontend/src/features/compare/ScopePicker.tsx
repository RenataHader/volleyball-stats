import type { Tournament } from '@/features/tournaments/catalog'
import { isScopeValid, type Scope } from './scope'

const fieldClass = 'rounded border border-slate-300 bg-white px-3 py-2 text-sm'
const buttonClass =
    'rounded-md border border-slate-300 px-3 py-2 text-sm font-semibold aria-pressed:border-orange-500 aria-pressed:bg-orange-50'

/** Wybór zakresu danych: ten mecz, cały turniej albo zakres dat (puste = wszystkie dane). */
export function ScopePicker({
                                scope,
                                tournaments,
                                emptyTournamentLabel,
                                onChange,
                            }: {
    scope: Scope
    tournaments: Tournament[]
    emptyTournamentLabel: string
    onChange: (scope: Scope) => void
}) {
    function chooseTournament() {
        const currentId = scope.type === 'dates' ? null : scope.tournamentId
        const tournament =
            tournaments.find((item) => item.id === currentId) ?? tournaments[0]

        if (tournament) {
            onChange({ type: 'tournament', tournamentId: tournament.id })
        }
    }

    return (
        <section className="card p-4">
            <h3 className="mb-3 font-semibold">Zakres danych</h3>

            <div className="flex flex-wrap items-center gap-2" role="group" aria-label="Zakres danych">
                {scope.type === 'match' && (
                    <button type="button" aria-pressed className={buttonClass}>
                        Ten mecz
                    </button>
                )}
                <button
                    type="button"
                    aria-pressed={scope.type === 'tournament'}
                    onClick={chooseTournament}
                    disabled={tournaments.length === 0}
                    className={buttonClass}
                >
                    Turniej
                </button>
                <button
                    type="button"
                    aria-pressed={scope.type === 'dates'}
                    onClick={() => onChange({ type: 'dates', from: '', to: '' })}
                    className={buttonClass}
                >
                    Zakres dat
                </button>
            </div>

            {scope.type === 'tournament' && (
                <label className="mt-3 flex flex-wrap items-center gap-2 text-sm">
                    Turniej
                    <select
                        value={tournaments.length > 0 ? scope.tournamentId : ''}
                        disabled={tournaments.length === 0}
                        onChange={(event) =>
                            onChange({ type: 'tournament', tournamentId: Number(event.target.value) })
                        }
                        className={fieldClass}
                    >
                        {tournaments.length === 0 && (
                            <option value="">{emptyTournamentLabel}</option>
                        )}
                        {tournaments.map((tournament) => (
                            <option key={tournament.id} value={tournament.id}>
                                {tournament.name} {tournament.season}
                            </option>
                        ))}
                    </select>
                </label>
            )}

            {scope.type === 'dates' && (
                <div className="mt-3 flex flex-wrap items-center gap-3 text-sm">
                    <label className="flex items-center gap-2">
                        Od
                        <input
                            type="date"
                            value={scope.from}
                            onChange={(event) => onChange({ ...scope, from: event.target.value })}
                            className={fieldClass}
                        />
                    </label>
                    <label className="flex items-center gap-2">
                        Do
                        <input
                            type="date"
                            value={scope.to}
                            onChange={(event) => onChange({ ...scope, to: event.target.value })}
                            className={fieldClass}
                        />
                    </label>
                    <span className="text-slate-500">
                        {scope.from || scope.to ? '' : 'Puste daty = wszystkie dostępne dane.'}
                    </span>
                </div>
            )}

            {!isScopeValid(scope) && (
                <p role="alert" className="mt-3 text-sm text-red-700">
                    Data początkowa nie może być późniejsza niż końcowa.
                </p>
            )}
        </section>
    )
}