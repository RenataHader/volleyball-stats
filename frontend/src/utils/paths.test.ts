import { describe, expect, it } from 'vitest'
import { paths } from './paths'

describe('paths', () => {
    it('buduje adresy zakładek turnieju', () => {
        expect(paths.tournamentTab(7)).toBe('/tournaments/7/matches')
        expect(paths.tournamentTab(7, 'players')).toBe('/tournaments/7/players')
    })

    it('dodaje set tylko gdy jest podany', () => {
        expect(paths.match(5)).toBe('/matches/5')
        expect(paths.match(5, null)).toBe('/matches/5')
        expect(paths.match(5, 2)).toBe('/matches/5?set=2')
    })

    it('pomija puste parametry zawodnika', () => {
        expect(paths.player(3)).toBe('/players/3')
        expect(paths.player(3, { tournamentId: 9 })).toBe('/players/3?tournamentId=9')
        expect(paths.player(3, { tournamentId: 9, matchId: 4, setNumber: 1 }))
            .toBe('/players/3?tournamentId=9&matchId=4&set=1')
    })

    it('adres reprezentacji zawiera turniej', () => {
        expect(paths.team(2, 9)).toBe('/teams/2?tournamentId=9')
    })
})
