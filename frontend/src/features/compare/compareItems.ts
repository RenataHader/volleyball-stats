import type { CompareItem } from './compareContext'

export function playerCompareItem(
    id: number,
    name: string,
    countryCode: string | null,
    teamName: string,
): CompareItem {
    return { kind: 'player', id, name, countryCode, subtitle: teamName }
}

export function teamCompareItem(
    id: number,
    name: string,
    countryCode: string | null,
    subtitle: string,
): CompareItem {
    return { kind: 'team', id, name, countryCode, subtitle }
}
