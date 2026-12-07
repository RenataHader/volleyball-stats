import { describe, expect, it } from 'vitest'
import { parseId } from './ids'

describe('parseId', () => {
    it('przyjmuje dodatnie liczby całkowite', () => {
        expect(parseId('42')).toBe(42)
    })

    it('odrzuca puste, ujemne, ułamkowe i nieliczbowe wartości', () => {
        for (const value of [undefined, null, '', '0', '-3', '1.5', '12abc', 'abc']) {
            expect(parseId(value)).toBeUndefined()
        }
    })

    it('odrzuca liczby spoza zakresu bezpiecznych całkowitych', () => {
        expect(parseId('99999999999999999999')).toBeUndefined()
    })
})
