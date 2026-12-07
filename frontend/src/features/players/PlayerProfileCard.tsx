import { playerCompareItem } from '@/features/compare/compareItems'
import type { ReactNode } from 'react'
import { StarButton } from '@/features/compare/StarButton'
import type { ScopeHint } from '@/features/compare/compareContext'
import { Flag } from '@/components/ui/Flag'
import { ageOn, yearsLabel } from '@/utils/age'
import { usePlayerBio } from './usePlayerBio'
import { Link } from 'react-router-dom'

/** Karta zawodnika: dane osobowe, gwiazdka porównania i miejsce na statystyki. */
export function PlayerProfileCard({
                                      playerId,
                                      tournamentId,
                                      teamId,
                                      name,
                                      profileTo,
                                      countryCode,
                                      teamName,
                                      positionText,
                                      shirtNumber,
                                      ageDate,
                                      hint,
                                      children,
                                      headerActions,
                                  }: {
    playerId: number
    tournamentId?: number
    teamId?: number
    name: string
    profileTo?: string
    countryCode: string | null
    teamName: string
    positionText: string
    shirtNumber?: number | null
    /** Na jaki dzień liczyć wiek (np. data meczu); domyślnie dziś. */
    ageDate?: Date | null
    hint?: ScopeHint
    children: ReactNode
    headerActions?: ReactNode
}) {
    const { data: bio } = usePlayerBio(playerId, tournamentId, teamId)

    const age = ageOn(bio?.birthDate ?? null, ageDate ?? undefined)
    const number = bio?.shirtNumber ?? shirtNumber ?? null
    const facts: [string, string][] = [
        ['Pozycja', positionText],
        ['Numer na koszulce', number === null ? '–' : String(number)],
        ['Wiek', age === null ? '–' : yearsLabel(age)],
        ['Wzrost', bio?.heightCm ? `${bio.heightCm} cm` : '–'],
    ]

    return (
        <section className="card p-4 sm:p-6">
            <div className="flex items-start justify-between gap-2">
                <h2 className="text-xl font-bold sm:text-2xl">
                    {profileTo ? (
                        <Link
                            to={profileTo}
                            className="text-blue-700 hover:underline focus-visible:underline"
                        >
                            {name.trim() || 'Zawodnik'}
                        </Link>
                    ) : (
                        name.trim() || 'Zawodnik'
                    )}
                </h2>
                <div className="flex shrink-0 items-center gap-1">
                    <StarButton
                        item={playerCompareItem(playerId, name.trim(), countryCode, teamName)}
                        hint={hint}
                        className={headerActions ? 'translate-x-8' : ''}
                    />
                    {headerActions}
                </div>
            </div>

            <p className="mt-1 flex items-center gap-2 text-sm text-slate-600">
                <Flag countryCode={countryCode} />
                {teamName}
            </p>

            <dl className="mt-3 space-y-1 text-sm">
                {facts.map(([label, value]) => (
                    <div key={label} className="flex gap-2">
                        <dt className="w-36 text-slate-600">{label}</dt>
                        <dd className="font-semibold">{value}</dd>
                    </div>
                ))}
            </dl>

            <div className="mt-5">{children}</div>
        </section>
    )
}