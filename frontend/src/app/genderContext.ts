import { createContext, useContext } from 'react'
import type { Gender } from '@/utils/labels'

export type GenderContextValue = {
    gender: Gender
    setGender: (gender: Gender) => void
}

export const GenderContext = createContext<GenderContextValue | null>(null)

export function useStoredGender(): GenderContextValue {
    const value = useContext(GenderContext)
    if (!value) {
        throw new Error('useStoredGender musi być użyty wewnątrz GenderProvider')
    }
    return value
}