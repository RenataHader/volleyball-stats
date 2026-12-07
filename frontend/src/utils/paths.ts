export type TournamentTab = 'matches' | 'players' | 'teams'

type PlayerQuery = {
    tournamentId?: number | null
    matchId?: number | null
    setNumber?: number | null
}

function withQuery(path: string, query: Record<string, number | null | undefined>): string {
    const params = new URLSearchParams()

    for (const [key, value] of Object.entries(query)) {
        if (value != null) params.set(key, String(value))
    }

    const text = params.toString()
    return text ? `${path}?${text}` : path
}

/** Wszystkie adresy aplikacji w jednym miejscu; zmiana trasy wymaga poprawki tylko tutaj i w router.tsx. */
export const paths = {
    tournamentTab: (tournamentId: number, tab: TournamentTab = 'matches') =>
        `/tournaments/${tournamentId}/${tab}`,

    match: (matchId: number, setNumber?: number | null) =>
        withQuery(`/matches/${matchId}`, { set: setNumber }),

    team: (teamId: number, tournamentId: number) =>
        withQuery(`/teams/${teamId}`, { tournamentId }),

    player: (playerId: number, { tournamentId, matchId, setNumber }: PlayerQuery = {}) =>
        withQuery(`/players/${playerId}`, { tournamentId, matchId, set: setNumber }),
}
