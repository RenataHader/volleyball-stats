import type { ReactNode } from 'react'
import {
    Bar,
    BarChart,
    CartesianGrid,
    Legend,
    PolarAngleAxis,
    PolarGrid,
    PolarRadiusAxis,
    Radar,
    RadarChart,
    ResponsiveContainer,
    Tooltip,
    XAxis,
    YAxis,
} from 'recharts'
import { formatPercent } from '@/utils/format'
import { itemKey } from './compareContext'
import { countMetrics, percentMetrics, type Entry, type MetricDef } from './compareMetrics'

type Row = Record<string, string | number | null>

function ChartCard({ title, note, children }: { title: string; note?: string; children: ReactNode }) {
    return (
        <section className="card p-4">
            <h3 className="mb-3 font-semibold">{title}</h3>
            {children}
            {note && <p className="mt-2 text-xs text-slate-500">{note}</p>}
        </section>
    )
}

/** Wiersze wykresu: jedna kategoria na statystykę, kolumna na każdą pozycję. */
function rowsFor(entries: Entry[], metrics: MetricDef[], scale: number): Row[] {
    return metrics.map((metric) => {
        const row: Row = { label: metric.label }
        for (const entry of entries) {
            const value = metric.value(entry)
            row[itemKey(entry.item)] = value === null ? null : value * scale
        }
        return row
    })
}

const percentText = (value: number) => `${value.toFixed(1).replace('.', ',')}%`

function GroupedBars({
                         entries,
                         metrics,
                         percent,
                     }: {
    entries: Entry[]
    metrics: MetricDef[]
    percent: boolean
}) {
    return (
        <div className="h-72 w-full" role="img" aria-label="Wykres słupkowy porównania">
            <ResponsiveContainer width="100%" height="100%">
                <BarChart data={rowsFor(entries, metrics, percent ? 100 : 1)}>
                    <CartesianGrid strokeDasharray="3 3" vertical={false} />
                    <XAxis dataKey="label" tick={{ fontSize: 12 }} interval={0} />
                    <YAxis
                        allowDecimals={false}
                        tick={{ fontSize: 12 }}
                        tickFormatter={(value: number) => (percent ? `${value}%` : String(value))}
                    />
                    <Tooltip
                        formatter={(value) =>
                            typeof value === 'number'
                                ? percent
                                    ? percentText(value)
                                    : String(value)
                                : '–'
                        }
                    />
                    <Legend />
                    {entries.map((entry) => (
                        <Bar
                            key={itemKey(entry.item)}
                            dataKey={itemKey(entry.item)}
                            name={entry.item.name}
                            fill={entry.color}
                            radius={[4, 4, 0, 0]}
                        />
                    ))}
                </BarChart>
            </ResponsiveContainer>
        </div>
    )
}

/** Radar: każda oś skalowana do najlepszego z porównywanych (= 100), prawdziwe wartości są w podpowiedzi. */
function RadarProfile({ entries }: { entries: Entry[] }) {
    const data: Row[] = percentMetrics.map((metric) => {
        const values = entries.map((entry) => metric.value(entry))
        const best = Math.max(0, ...values.map((value) => value ?? 0))
        const row: Row = { label: metric.label }

        entries.forEach((entry, index) => {
            const value = values[index]
            const key = itemKey(entry.item)
            row[key] = best > 0 && value !== null && value > 0 ? (value / best) * 100 : 0
            row[`raw:${key}`] = value
        })

        return row
    })

    return (
        <div className="h-80 w-full" role="img" aria-label="Wykres radarowy porównania">
            <ResponsiveContainer width="100%" height="100%">
                <RadarChart data={data} outerRadius="70%">
                    <PolarGrid />
                    <PolarAngleAxis dataKey="label" tick={{ fontSize: 12 }} />
                    <PolarRadiusAxis domain={[0, 100]} tick={false} axisLine={false} />
                    {entries.map((entry) => (
                        <Radar
                            key={itemKey(entry.item)}
                            dataKey={itemKey(entry.item)}
                            name={entry.item.name}
                            stroke={entry.color}
                            fill={entry.color}
                            fillOpacity={0.15}
                        />
                    ))}
                    <Legend />
                    <Tooltip
                        formatter={(_value, _name, item) => {
                            const raw = (item.payload as Row | undefined)?.[`raw:${String(item.dataKey)}`]
                            return typeof raw === 'number' ? formatPercent(raw) : '–'
                        }}
                    />
                </RadarChart>
            </ResponsiveContainer>
        </div>
    )
}

export function CompareCharts({ entries }: { entries: Entry[] }) {
    return (
        <div className="space-y-4">
            <ChartCard title="Skuteczność liczbowa">
                <GroupedBars entries={entries} metrics={countMetrics} percent={false} />
            </ChartCard>
            <ChartCard title="Skuteczność procentowa">
                <GroupedBars entries={entries} metrics={percentMetrics} percent />
            </ChartCard>
            <ChartCard
                title="Profil"
            >
                <RadarProfile entries={entries} />
            </ChartCard>
        </div>
    )
}