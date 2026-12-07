import { describe, expect, it } from 'vitest'
import { formatDate, formatDay, formatInt, formatPercent } from './format'

describe('formatPercent', () => {
    it('formatuje z polskim przecinkiem', () => {
        expect(formatPercent(0.4523)).toBe('45,2%')
    })

    it('pokazuje myślnik dla braku danych', () => {
        expect(formatPercent(null)).toBe('–')
    })
})

describe('formatInt', () => {
    it('pokazuje liczbę albo myślnik', () => {
        expect(formatInt(7)).toBe('7')
        expect(formatInt(null)).toBe('–')
    })
})

describe('formatDay i formatDate', () => {
    const date = new Date('2024-06-15T12:00:00Z')

    it('formatuje w polskim zapisie', () => {
        expect(formatDay(date)).toBe('15 czerwca')
        expect(formatDate(date)).toBe('15 czerwca 2024')
    })

    it('zwraca null dla braku lub nieprawidłowej daty', () => {
        expect(formatDay(null)).toBeNull()
        expect(formatDate(new Date('nie-data'))).toBeNull()
    })
})
