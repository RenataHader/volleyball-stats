export type Gender = 'MEN' | 'WOMEN'

export const genderButtonLabel: Record<Gender, string> = {
    WOMEN: 'Kobiety',
    MEN: 'Mężczyźni',
}

export const genderGenitive: Record<Gender, string> = {
    WOMEN: 'kobiet',
    MEN: 'mężczyzn',
}

export const playersTabLabel: Record<Gender, string> = {
    WOMEN: 'Zawodniczki',
    MEN: 'Zawodnicy',
}

export type PlayerPosition =
    | 'SETTER'
    | 'OUTSIDE_HITTER'
    | 'OPPOSITE'
    | 'MIDDLE_BLOCKER'
    | 'LIBERO'
    | 'UNKNOWN'

// Kolejność pozycji w filtrach.
export const positionOrder: PlayerPosition[] = [
    'SETTER',
    'OUTSIDE_HITTER',
    'OPPOSITE',
    'MIDDLE_BLOCKER',
    'LIBERO',
]

const allPositions: PlayerPosition[] = [...positionOrder, 'UNKNOWN']

export function toPosition(value: string | undefined): PlayerPosition {
    return allPositions.find((p) => p === value) ?? 'UNKNOWN'
}

export function positionLabel(
    position: PlayerPosition,
    gender: Gender | null,
): string {
    const f = gender === 'WOMEN'
    switch (position) {
        case 'SETTER':
            return f ? 'Rozgrywająca' : 'Rozgrywający'
        case 'OUTSIDE_HITTER':
            return f ? 'Przyjmująca' : 'Przyjmujący'
        case 'OPPOSITE':
            return f ? 'Atakująca' : 'Atakujący'
        case 'MIDDLE_BLOCKER':
            return f ? 'Środkowa' : 'Środkowy'
        case 'LIBERO':
            return 'Libero'
        default:
            return '–'
    }
}