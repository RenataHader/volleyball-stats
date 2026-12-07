import { QueryClient, QueryClientProvider } from '@tanstack/react-query'
import type { ReactNode } from 'react'
import { GenderProvider } from './GenderProvider'
import { CompareProvider } from '@/features/compare/CompareProvider'

const queryClient = new QueryClient({
    defaultOptions: {
        queries: {
            staleTime: 60_000,
            retry: 1,
            refetchOnWindowFocus: false,
        },
    },
})

export function Providers({ children }: { children: ReactNode }) {
    return (
        <QueryClientProvider client={queryClient}>
            <GenderProvider>
                <CompareProvider>{children}</CompareProvider>
            </GenderProvider>
        </QueryClientProvider>
    )
}