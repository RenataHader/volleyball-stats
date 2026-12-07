import { formatInt, formatPercent } from '@/utils/format'
import { itemKey } from './compareContext'
import {
    countMetrics,
    matchesMetric,
    percentMetrics,
    teamRecordMetrics,
    type Entry,
    type MetricDef,
} from './compareMetrics'

/** Klucze pozycji z najlepszą wartością; brak, gdy nie ma czego porównać lub wszystkie są równe. */
function bestKeys(entries: Entry[], metric: MetricDef): Set<string> {
    const scored = entries.flatMap((entry) => {
        const value = metric.value(entry)
        return value === null ? [] : [{ key: itemKey(entry.item), value }]
    })
    if (scored.length < 2) return new Set()

    const values = scored.map((item) => item.value)
    const best = metric.lowerIsBetter ? Math.min(...values) : Math.max(...values)
    if (values.every((value) => value === best)) return new Set()

    return new Set(scored.filter((item) => item.value === best).map((item) => item.key))
}

export function CompareTable({ entries, isTeam }: { entries: Entry[]; isTeam: boolean }) {
    const metrics = [
        matchesMetric,
        ...(isTeam ? teamRecordMetrics : []),
        ...countMetrics,
        ...percentMetrics,
    ]

    return (
        <section className="overflow-hidden card">
            <h3 className="px-4 py-3 font-semibold">Tabela porównawcza</h3>
            <div className="overflow-x-auto">
                <table className="w-full min-w-[32rem] text-sm">
                    <thead className="bg-slate-100 text-slate-700">
                    <tr>
                        <th scope="col" className="px-4 py-3 text-left">Statystyka</th>
                        {entries.map((entry) => (
                            <th key={itemKey(entry.item)} scope="col" className="px-4 py-3 text-right">
                                    <span className="inline-flex items-center gap-2">
                                        <span
                                            aria-hidden="true"
                                            className="h-3 w-3 rounded-full"
                                            style={{ backgroundColor: entry.color }}
                                        />
                                        {entry.item.name}
                                    </span>
                            </th>
                        ))}
                    </tr>
                    </thead>
                    <tbody className="divide-y divide-slate-200">
                    {metrics.map((metric) => {
                        const best = bestKeys(entries, metric)
                        return (
                            <tr key={metric.key}>
                                <th scope="row" className="px-4 py-2 text-left font-medium text-slate-700">
                                    {metric.label}
                                </th>
                                {entries.map((entry) => {
                                    const value = metric.value(entry)
                                    const isBest = best.has(itemKey(entry.item))
                                    return (
                                        <td
                                            key={itemKey(entry.item)}
                                            className={`px-4 py-2 text-right tabular-nums ${
                                                isBest ? 'bg-emerald-50 font-bold text-emerald-800' : ''
                                            }`}
                                        >
                                            {metric.kind === 'percent'
                                                ? formatPercent(value)
                                                : formatInt(value)}
                                        </td>
                                    )
                                })}
                            </tr>
                        )
                    })}
                    </tbody>
                </table>
            </div>
            <p className="px-4 py-2 text-xs text-slate-500">
                Zielone tło: najlepsza wartość (przy błędach i porażkach najmniejsza).
            </p>
        </section>
    )
}