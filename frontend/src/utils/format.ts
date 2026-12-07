const percentFormat = new Intl.NumberFormat('pl-PL', {
    minimumFractionDigits: 1,
    maximumFractionDigits: 1,
})

/** Ułamek 0–1 jako procent z polskim przecinkiem, np. 0.452 → „45,2%". */
export function formatPercent(value: number | null): string {
    return value === null ? '–' : `${percentFormat.format(value * 100)}%`
}

export function formatInt(value: number | null): string {
    return value === null ? '–' : String(value)
}

/** Imię i nazwisko w jednej linii; puste części są pomijane. */
export function personName(person: { name: string; surname: string }): string {
    return `${person.name} ${person.surname}`.trim()
}

// Wszystkie daty w aplikacji pokazujemy w jednej strefie, niezależnie od ustawień przeglądarki.
const APP_TIME_ZONE = 'Europe/Warsaw'

const dayFormat = new Intl.DateTimeFormat('pl-PL', {
    day: 'numeric',
    month: 'long',
    timeZone: APP_TIME_ZONE,
})
const dateFormat = new Intl.DateTimeFormat('pl-PL', {
    dateStyle: 'long',
    timeZone: APP_TIME_ZONE,
})
const dateTimeFormat = new Intl.DateTimeFormat('pl-PL', {
    dateStyle: 'long',
    timeStyle: 'short',
    timeZone: APP_TIME_ZONE,
})

function format(formatter: Intl.DateTimeFormat, date: Date | null | undefined): string | null {
    return date && Number.isFinite(date.getTime()) ? formatter.format(date) : null
}

/** „15 czerwca”; null, gdy brak daty albo jest nieprawidłowa. */
export const formatDay = (date: Date | null | undefined) => format(dayFormat, date)

/** „15 czerwca 2024”. */
export const formatDate = (date: Date | null | undefined) => format(dateFormat, date)

/** „15 czerwca 2024 20:00”. */
export const formatDateTime = (date: Date | null | undefined) => format(dateTimeFormat, date)
