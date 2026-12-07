import type { ReactNode } from 'react'
import type { Gender } from '@/utils/labels'
import { useLocalStorageState } from '@/utils/useLocalStorageState'
import { GenderContext } from './genderContext'

const STORAGE_KEY = 'volleyball.gender'

const parseGender = (raw: string): Gender | null =>
    raw === 'MEN' || raw === 'WOMEN' ? raw : null

export function GenderProvider({ children }: { children: ReactNode }) {
    const [gender, setGender] = useLocalStorageState<Gender>(
        STORAGE_KEY, 'WOMEN', parseGender, String,
    )

    return (
        <GenderContext.Provider value={{ gender, setGender }}>
            {children}
        </GenderContext.Provider>
    )
}
