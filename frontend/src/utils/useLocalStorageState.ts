import { useEffect, useState, type Dispatch, type SetStateAction } from 'react'

/**
 * Stan zapisywany w localStorage. Gdy pamięć jest niedostępna albo zapisana wartość jest błędna
 * (parse zwraca null), startujemy od {@code initial}, a zapis jest tylko wygodą.
 */
export function useLocalStorageState<T>(
    key: string,
    initial: T,
    parse: (raw: string) => T | null,
    serialize: (value: T) => string = JSON.stringify,
): [T, Dispatch<SetStateAction<T>>] {
    const [value, setValue] = useState<T>(() => {
        try {
            const raw = localStorage.getItem(key)
            return raw === null ? initial : (parse(raw) ?? initial)
        } catch {
            return initial
        }
    })

    useEffect(() => {
        try {
            localStorage.setItem(key, serialize(value))
        } catch {
            /* brak dostępu do pamięci przeglądarki: stan działa, ale nie przetrwa odświeżenia */
        }
    }, [key, value, serialize])

    return [value, setValue]
}
