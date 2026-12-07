import type { StatLine } from '@/api/statModels'
import { formatInt, formatPercent } from '@/utils/format'

/** Jedna statystyka: etykieta, sposób odczytu ze StatLine i sposób wyświetlania. */
export type StatDef = {
    key: string
    label: string
    kind: 'count' | 'percent'
    value: (line: StatLine) => number | null
    /** Przy błędach lepsza jest mniejsza wartość. */
    lowerIsBetter?: boolean
}

export const statDefs = {
    points: { key: 'points', label: 'Punkty', kind: 'count', value: (l) => l.totals.points },
    attackPoints: { key: 'attackPoints', label: 'Punkty z ataku', kind: 'count', value: (l) => l.totals.attackPoints },
    attackAttempts: { key: 'attackAttempts', label: 'Próby ataku', kind: 'count', value: (l) => l.totals.attackAttempts },
    blockPoints: { key: 'blockPoints', label: 'Punkty blokiem', kind: 'count', value: (l) => l.totals.blockPoints },
    aces: { key: 'aces', label: 'Asy', kind: 'count', value: (l) => l.totals.aces },
    serveErrors: {
        key: 'serveErrors', label: 'Błędy zagrywki', kind: 'count',
        value: (l) => l.totals.serveErrors, lowerIsBetter: true,
    },
    ownErrors: {
        key: 'ownErrors', label: 'Błędy własne', kind: 'count',
        value: (l) => l.derived.ownErrors, lowerIsBetter: true,
    },
    attackPercent: { key: 'attackPercent', label: 'Skuteczność ataku', kind: 'percent', value: (l) => l.derived.attackPercent },
    receptionPerfectPercent: {
        key: 'receptionPerfectPercent', label: 'Perfekcyjne przyjęcie', kind: 'percent',
        value: (l) => l.derived.receptionPerfectPercent,
    },
    digPercent: { key: 'digPercent', label: 'Skuteczność obrony', kind: 'percent', value: (l) => l.derived.digPercent },
} as const satisfies Record<string, StatDef>

/** Kafelki na karcie zawodnika. */
export const playerStatDefs: StatDef[] = [
    statDefs.points,
    statDefs.attackPoints,
    statDefs.attackPercent,
    statDefs.blockPoints,
    statDefs.aces,
    statDefs.serveErrors,
    statDefs.ownErrors,
    statDefs.receptionPerfectPercent,
    statDefs.digPercent,
]

/** Wiersze porównania drużyn na stronie meczu. */
export const teamMatchStatDefs: StatDef[] = [
    statDefs.points,
    statDefs.attackPoints,
    statDefs.attackAttempts,
    statDefs.attackPercent,
    statDefs.blockPoints,
    statDefs.aces,
    statDefs.serveErrors,
    statDefs.ownErrors,
    statDefs.receptionPerfectPercent,
]

export function formatStat(def: StatDef, line: StatLine): string {
    const value = def.value(line)
    return def.kind === 'percent' ? formatPercent(value) : formatInt(value)
}
