import type { Schemas } from '@/api/client'
import { toStatLine, type StatLine } from '@/api/statModels'
import { toPosition, type PlayerPosition } from '@/utils/labels'

export type PlayerLine = StatLine & {
    playerId: number
    tournamentTeamId: number
    name: string
    surname: string
    shirtNumber: number | null
    position: PlayerPosition
    captain: boolean
}

export type TeamLine = StatLine & {
    tournamentTeamId: number
    opponentErrorPoints: number
}

/** Ten sam kształt dla statystyk meczu i seta. */
export function toPlayerLine(dto: Schemas['PlayerStatLine']): PlayerLine {
    return {
        ...toStatLine(dto),
        playerId: dto.playerId ?? 0,
        tournamentTeamId: dto.tournamentTeamId ?? 0,
        name: dto.name ?? '',
        surname: dto.surname ?? '',
        shirtNumber: dto.shirtNumber ?? null,
        position: toPosition(dto.position),
        captain: dto.captain ?? false,
    }
}

export function toTeamLine(dto: Schemas['TeamStatLine']): TeamLine {
    return {
        ...toStatLine(dto),
        tournamentTeamId: dto.tournamentTeamId ?? 0,
        opponentErrorPoints: dto.opponentErrorPoints ?? 0,
    }
}

/** Statystyki seta nie niosą informacji o kapitanie, więc bierzemy ją z listy zawodników meczu. */
export function withCaptains(setPlayers: PlayerLine[], matchPlayers: PlayerLine[]): PlayerLine[] {
    const captainIds = new Set(
        matchPlayers.filter((player) => player.captain).map((player) => player.playerId),
    )
    return setPlayers.map((player) => ({ ...player, captain: captainIds.has(player.playerId) }))
}
