import { paths } from '@/utils/paths'
import { useState } from 'react'
import { useQuery } from '@tanstack/react-query'
import { Link } from 'react-router-dom'
import {
    CartesianGrid,
    Line,
    LineChart,
    ResponsiveContainer,
    Tooltip,
    XAxis,
    YAxis,
} from 'recharts'
import { api, unwrap } from '@/api/client'
import { Empty, ErrorBox, Loading } from '@/components/ui/Status'
import { statDefs } from '@/features/stats/statDefs'
import { formatDay } from '@/utils/format'
import { keys } from '@/api/queryKeys'

// Statystyki dostępne w wykresie; klucze są polami wiersza z backendu.
const metrics = [
    statDefs.points,
    statDefs.attackPoints,
    statDefs.blockPoints,
    statDefs.aces,
] as const

export function PlayerMatchBreakdown({
                                         playerId,
                                         tournamentId,
                                         teamId,
                                     }: {
    playerId: number
    tournamentId: number
    teamId: number
}) {
    const [metric, setMetric] = useState<(typeof metrics)[number]>(metrics[0])

    const { data, isPending, isError, error } = useQuery({
        queryKey: keys.playerMatches(playerId, tournamentId, teamId),
        queryFn: async () =>
            unwrap(
                await api.GET('/api/statistics/players/{playerId}/matches', {
                    params: {
                        path: { playerId },
                        query: { tournamentId, teamId },
                    },
                }),
            ),
    })

    const points = (data ?? [])
        .map((row) => {
            const date = row.matchDate ? new Date(row.matchDate) : null
            const label = formatDay(date)

            return {
                matchId: row.matchId,
                opponent: row.opponentName ?? 'Nieznany przeciwnik',
                date: label,
                timestamp: label && date ? date.getTime() : Number.POSITIVE_INFINITY,
                value: row[metric.key] ?? null,
            }
        })
        .sort((a, b) => a.timestamp - b.timestamp || (a.matchId ?? 0) - (b.matchId ?? 0))
        .map((point, index) => ({ ...point, index }))

    return (
        <section className="card">
            <h2 className="px-4 py-3 font-bold">Mecze uwzględnione w statystykach</h2>

            {isPending ? (
                <Loading />
            ) : isError ? (
                <ErrorBox error={error} />
            ) : points.length === 0 ? (
                <Empty>Brak występów uwzględnionych w podsumowaniu.</Empty>
            ) : (
                <>
                    <div className="px-4 pb-4">
                        <label className="flex flex-wrap items-center gap-2 text-sm font-medium">
                            Statystyka
                            <select
                                value={metric.key}
                                onChange={(event) => {
                                    const selected = metrics.find(
                                        (item) => item.key === event.target.value,
                                    )

                                    if (selected) setMetric(selected)
                                }}
                                className="rounded-md border border-slate-300 bg-white px-3 py-2"
                            >
                                {metrics.map((item) => (
                                    <option key={item.key} value={item.key}>
                                        {item.label}
                                    </option>
                                ))}
                            </select>
                        </label>
                    </div>

                    <div className="overflow-x-auto px-2">
                        <div
                            className="h-72"
                            style={{ minWidth: Math.max(360, points.length * 110 + 70) }}
                        >
                            <ResponsiveContainer width="100%" height="100%">
                                <LineChart
                                    data={points}
                                    margin={{ top: 12, right: 24, bottom: 8, left: 0 }}
                                >
                                    <CartesianGrid vertical={false} stroke="#e2e8f0" />

                                    <XAxis
                                        dataKey="index"
                                        type="category"
                                        interval={0}
                                        height={52}
                                        tickMargin={8}
                                        tickLine={false}
                                        padding={{ left: 44, right: 44 }}
                                        tick={({ x, y, payload }) => {
                                            const point = points[Number(payload?.value)]
                                            if (!point) return null

                                            const label = (
                                                <>
                                                    <span className="block truncate text-xs font-semibold">
                                                        {point.opponent}
                                                    </span>
                                                    <span className="block text-[11px] text-slate-500">
                                                        {point.date ?? 'Brak daty'}
                                                    </span>
                                                </>
                                            )

                                            return (
                                                <foreignObject x={Number(x) - 52} y={y} width={104} height={44}>
                                                    <div className="px-1 pt-1 text-center">
                                                        {point.matchId == null ? (
                                                            <span className="block text-slate-700">{label}</span>
                                                        ) : (
                                                            <Link
                                                                to={paths.player(playerId, { tournamentId, matchId: point.matchId })}
                                                                className="block rounded text-blue-700 hover:underline focus-visible:underline"
                                                            >
                                                                {label}
                                                            </Link>
                                                        )}
                                                    </div>
                                                </foreignObject>
                                            )
                                        }}
                                    />

                                    <YAxis
                                        allowDecimals={false}
                                        domain={[0, 'auto']}
                                        width={44}
                                        tick={{ fontSize: 12 }}
                                    />

                                    <Tooltip
                                        labelFormatter={(index) => {
                                            const point = points[Number(index)]
                                            if (!point) return ''

                                            return point.date
                                                ? `${point.opponent} · ${point.date}`
                                                : point.opponent
                                        }}
                                    />

                                    <Line
                                        type="linear"
                                        dataKey="value"
                                        name={metric.label}
                                        stroke="#1d4ed8"
                                        strokeWidth={2}
                                        dot={{ r: 4, fill: '#1d4ed8' }}
                                        activeDot={{ r: 6 }}
                                        isAnimationActive={false}
                                    />
                                </LineChart>
                            </ResponsiveContainer>
                        </div>
                    </div>
                </>
            )}
        </section>
    )
}