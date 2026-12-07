export const keys = {
    tournaments: (filters: object) => ['tournaments', filters] as const,
    tournamentMatches: (id: number) => ['tournament', id, 'matches'] as const,
    matchStatistics: (id: number | undefined) => ['match', id, 'statistics'] as const,
    teamStatistics: (filters: object) => ['statistics', 'teams', filters] as const,
    playerStatistics: (filters: object) => ['statistics', 'players', filters] as const,
    playerBio: (playerId: number, tournamentId?: number, teamId?: number) => ['player', playerId, 'bio', tournamentId ?? null, teamId ?? null] as const,
    playerMatches: (playerId: number, tournamentId: number, teamId: number) =>
        ['statistics', 'players', playerId, 'matches', tournamentId, teamId] as const,
    compareSearch: (kind: 'player' | 'team', filters: object) => ['compare', 'search', kind, filters] as const,
    setStatistics: (matchId: number, setNumber: number | null) => ['match', matchId, 'set', setNumber, 'statistics'] as const,
}