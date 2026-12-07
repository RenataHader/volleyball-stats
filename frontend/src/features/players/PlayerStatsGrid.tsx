import type { StatLine } from '@/api/statModels'
import { formatStat, playerStatDefs } from '@/features/stats/statDefs'

/** Kafelki ze statystykami zawodnika; wskaźniki procentowe pochodzą z backendu. */
export function PlayerStatsGrid({ line }: { line: StatLine }) {
    return (
        <dl className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-5">
            {playerStatDefs.map((def) => (
                <div key={def.key} className="rounded-md bg-slate-50 p-3">
                    <dt className="text-xs text-slate-600">{def.label}</dt>
                    <dd className="mt-1 text-lg font-bold tabular-nums">{formatStat(def, line)}</dd>
                </div>
            ))}
        </dl>
    )
}
