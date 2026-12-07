import type { Schemas } from '@/api/client'
import type { Gender } from '@/utils/labels'
import { getCompetition, type CompetitionKey } from './competition'

export type Tournament = {
    id: number
    name: string
    season: string
    gender: Gender | null
    competition: CompetitionKey
    startDate: string | null
    endDate: string | null
}

export function toTournament(dto: Schemas['TournamentResponse']): Tournament {
    const name = dto.name ?? ''
    return {
        id: dto.id ?? 0,
        name,
        season: dto.season ?? '',
        gender: dto.gender === 'MEN' || dto.gender === 'WOMEN' ? dto.gender : null,
        competition: getCompetition(name),
        startDate: dto.startDate ?? null,
        endDate: dto.endDate ?? null,
    }
}

export function newestFirst(a: Tournament, b: Tournament): number {
    return (
        b.season.localeCompare(a.season) ||
        (b.startDate ?? '').localeCompare(a.startDate ?? '')
    )
}

/** Wszystkie edycje tego samego turnieju (ten sam rodzaj i płeć), od najnowszej. */
export function editionsOf(catalog: Tournament[], t: Tournament): Tournament[] {
    return catalog
        .filter((x) => x.gender === t.gender && x.competition === t.competition)
        .sort(newestFirst)
}

/** Najnowsza edycja danego rodzaju turnieju dla danej płci. */
export function latestFor(
    catalog: Tournament[],
    gender: Gender,
    competition: CompetitionKey,
): Tournament | undefined {
    return catalog
        .filter((t) => t.gender === gender && t.competition === competition)
        .sort(newestFirst)[0]
}

/** Najnowszy turniej danej płci, niezależnie od rodzaju. */
export function newestForGender(
    catalog: Tournament[],
    gender: Gender,
): Tournament | undefined {
    return catalog.filter((t) => t.gender === gender).sort(newestFirst)[0]
}

/** Ten sam turniej dla drugiej płci (ten sam sezon, a jak go nie ma, to najnowszy). */
export function counterpart(
    catalog: Tournament[],
    current: Tournament,
    gender: Gender,
): Tournament | undefined {
    const same = catalog
        .filter((t) => t.gender === gender && t.competition === current.competition)
        .sort(newestFirst)
    return same.find((t) => t.season === current.season) ?? same[0]
}