import { Outlet } from 'react-router-dom'
import { CompareBar } from '@/features/compare/CompareBar'
import { Header } from './Header'

export function AppLayout() {
    return (
        <div className="min-h-screen">
            <Header />
            <main className="mx-auto max-w-7xl px-4 py-6 md:py-8">
                <Outlet />
            </main>
            <CompareBar />
        </div>
    )
}