import { describe, expect, it } from 'vitest'
import { ageOn, yearsLabel } from './age'

describe('ageOn', () => {
    it('liczy wiek przed urodzinami w danym roku', () => {
        expect(ageOn('1995-06-15', new Date(2024, 5, 14))).toBe(28)
    })

    it('liczy wiek w dniu urodzin', () => {
        expect(ageOn('1995-06-15', new Date(2024, 5, 15))).toBe(29)
    })

    it('zwraca null bez daty', () => {
        expect(ageOn(null)).toBeNull()
    })
})

describe('yearsLabel', () => {
    it('odmienia lata', () => {
        expect(yearsLabel(22)).toBe('22 lata')
        expect(yearsLabel(27)).toBe('27 lat')
        expect(yearsLabel(12)).toBe('12 lat')
    })
})