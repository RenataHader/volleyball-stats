import { useEffect, useState } from 'react'

/** Zwraca wartość z opóźnieniem, żeby nie odpytywać backendu po każdej wpisanej literze. */
export function useDebouncedValue<T>(value: T, delayMs = 300): T {
    const [debounced, setDebounced] = useState(value)

    useEffect(() => {
        const timer = window.setTimeout(() => setDebounced(value), delayMs)
        return () => window.clearTimeout(timer)
    }, [value, delayMs])

    return debounced
}