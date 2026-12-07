import type { Derived, Totals } from '@/api/statModels'
import { statDefs, type StatDef } from '@/features/stats/statDefs'
import type { CompareItem } from './compareContext'

/** Kolory pozycji: pomarańczowy i niebieski jak na makiecie, potem kolejne. */
export const compareColors = [
    '#f97316',
    '#2563eb',
    '#16a34a',
    '#9333ea',
    '#e11d48',
    '#0891b2',
]

export type TeamExtras = {
    wins: number
    losses: number
    setsWon: number
    setsLost: number
    opponentErrorPoints: number
}

/** Dane jednej porównywanej pozycji w wybranym zakresie. */
export type Entry = {
    item: CompareItem
    color: string
    /** false = w tym zakresie brak statystyk (np. zawodnik nie grał). */
    found: boolean
    matches: number
    totals: Totals
    derived: Derived
    team: TeamExtras | null
}

export type MetricDef = {
    key: string
    label: string
    kind: StatDef['kind']
    value: (entry: Entry) => number | null
    /** Przy błędach lepsza jest mniejsza wartość. */
    lowerIsBetter?: boolean
}

function metric(
    key: string,
    label: string,
    kind: MetricDef['kind'],
    read: (entry: Entry) => number | null,
    lowerIsBetter = false,
): MetricDef {
    return {
        key,
        label,
        kind,
        lowerIsBetter,
        value: (entry) => (entry.found ? read(entry) : null),
    }
}

/** Entry ma sumy i wskaźniki jak StatLine, więc korzysta ze wspólnych definicji statystyk. */
const fromStat = (def: StatDef) =>
    metric(def.key, def.label, def.kind, (entry) => def.value(entry), def.lowerIsBetter)

export const countMetrics: MetricDef[] = [
    statDefs.points,
    statDefs.attackPoints,
    statDefs.blockPoints,
    statDefs.aces,
    statDefs.ownErrors,
].map(fromStat)

export const percentMetrics: MetricDef[] = [
    statDefs.attackPercent,
    statDefs.receptionPerfectPercent,
    statDefs.digPercent,
].map(fromStat)

/** Dodatkowe wiersze tabeli dla reprezentacji (bilans meczów i setów). */
export const teamRecordMetrics: MetricDef[] = [
    metric('wins', 'Zwycięstwa', 'count', (e) => e.team?.wins ?? null),
    metric('losses', 'Porażki', 'count', (e) => e.team?.losses ?? null, true),
    metric('setsWon', 'Sety wygrane', 'count', (e) => e.team?.setsWon ?? null),
    metric('setsLost', 'Sety przegrane', 'count', (e) => e.team?.setsLost ?? null, true),
]

export const matchesMetric: MetricDef = metric('matches', 'Mecze', 'count', (e) => e.matches)