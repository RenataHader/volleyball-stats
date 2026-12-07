import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { keys } from '@/api/queryKeys'
import { Flag } from '@/components/ui/Flag'
import { fetchPlayerRows } from '@/features/players/usePlayerStatistics'
import { fetchTeamRows } from '@/features/teams/useTeamStatistics'
import { personName } from '@/utils/format'
import { playerCompareItem, teamCompareItem } from './compareItems'
import { genderButtonLabel } from '@/utils/labels'
import { useDebouncedValue } from '@/utils/useDebouncedValue'
import { useCompare, type CompareItem, type CompareKind } from './compareContext'
import { StarButton } from './StarButton'
import { useStoredGender } from '@/app/genderContext'

const MAX_RESULTS = 20

function useSearchResults(kind: CompareKind, search: string): CompareItem[] | undefined {
    const { gender } = useStoredGender()
    const filters = {
        search: search || undefined,
        gender: kind === 'team' ? gender : undefined,
    }

    const { data } = useQuery({
        queryKey: keys.compareSearch(kind, filters),
        queryFn: async (): Promise<CompareItem[]> => {
            if (kind === 'player') {
                const seen = new Set<number>()

                return (await fetchPlayerRows(filters))
                    .filter((row) => !seen.has(row.playerId) && seen.add(row.playerId))
                    .map((row) => playerCompareItem(
                        row.playerId, personName(row), row.countryCode, row.teamName,
                    ))
            }

            return (await fetchTeamRows(filters)).map((row) => teamCompareItem(
                row.id, row.name, row.countryCode,
                row.gender ? genderButtonLabel[row.gender] : '',
            ))
        },
        // Zawodników szukamy od 2 liter, a listę drużyn można pokazać od razu.
        enabled: kind === 'team' || search.length >= 2,
    })

    return data
}

export function AddToCompare() {
    const { kind: lockedKind } = useCompare()
    const [pickedKind, setPickedKind] = useState<CompareKind>('team')
    const [text, setText] = useState('')
    const search = useDebouncedValue(text.trim())

    const kind = lockedKind ?? pickedKind
    const results = useSearchResults(kind, search)
    const visible = (results ?? [])
        .toSorted((a, b) => a.name.localeCompare(b.name, 'pl'))
        .slice(0, MAX_RESULTS)

    const fieldClass = 'w-full rounded border border-slate-300 bg-white px-3 py-2 text-sm'

    return (
        <section className="card p-4">
            <h3 className="mb-3 font-semibold">Dodaj do porównania</h3>

            {lockedKind === null ? (
                <div className="mb-3 flex gap-2" role="group" aria-label="Co porównujesz">
                    {(['player', 'team'] as const).map((option) => (
                        <button
                            key={option}
                            type="button"
                            aria-pressed={pickedKind === option}
                            onClick={() => setPickedKind(option)}
                            className="rounded-md border border-slate-300 px-3 py-2 text-sm font-semibold aria-pressed:border-orange-500 aria-pressed:bg-orange-50"
                        >
                            {option === 'player' ? 'Zawodnicy' : 'Reprezentacje'}
                        </button>
                    ))}
                </div>
            ) : (
                <p className="mb-3 text-sm text-slate-600">
                    Porównujesz {lockedKind === 'player' ? 'zawodników' : 'reprezentacje'}. Aby
                    zmienić rodzaj, wyczyść porównanie.
                </p>
            )}

            <input
                type="search"
                value={text}
                onChange={(event) => setText(event.target.value)}
                aria-label={kind === 'player' ? 'Szukaj zawodnika' : 'Szukaj reprezentacji'}
                placeholder={
                    kind === 'player' ? 'Wpisz nazwisko lub imię (min. 2 litery)…' : 'Szukaj reprezentacji…'
                }
                className={fieldClass}
            />

            <ul className="mt-3 max-h-72 divide-y divide-slate-100 overflow-y-auto">
                {visible.map((item) => (
                    <li key={`${item.kind}:${item.id}`} className="flex items-center gap-3 py-1">
                        <StarButton item={item} />
                        <Flag countryCode={item.countryCode} />
                        <span className="min-w-0 flex-1 truncate text-sm">
                            <span className="font-medium">{item.name}</span>
                            {item.subtitle && (
                                <span className="text-slate-500"> · {item.subtitle}</span>
                            )}
                        </span>
                    </li>
                ))}
                {results !== undefined && visible.length === 0 && (
                    <li className="py-3 text-sm text-slate-500">Brak wyników.</li>
                )}
            </ul>
        </section>
    )
}