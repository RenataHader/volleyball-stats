import type { ComponentType } from 'react'
import { createBrowserRouter, Navigate } from 'react-router-dom'
import { AppLayout } from '@/components/layout/AppLayout'
import { NotFoundPage } from '@/components/ui/NotFoundPage'
import { PlaceholderPage } from '@/components/ui/PlaceholderPage'
import { Loading } from '@/components/ui/Status'
import { HomePage } from '@/features/dashboard/HomePage'
import { MatchesTab } from '@/features/matches/MatchesTab'
import { PlayersTab } from '@/features/players/PlayersTab'
import { TeamsTab } from '@/features/teams/TeamsTab'
import { TournamentLayout } from '@/features/tournaments/TournamentLayout'

/**
 * Strona ładowana dopiero przy wejściu na jej adres. Dzięki temu recharts (wykresy w porównaniu
 * i na profilu zawodnika) nie trafia do paczki, którą pobiera każdy odwiedzający.
 */
function lazyPage<Name extends string>(
    load: () => Promise<Record<Name, ComponentType>>,
    name: Name,
) {
    return async () => ({ Component: (await load())[name] })
}

export const router = createBrowserRouter([
    {
        path: '/',
        element: <AppLayout />,
        hydrateFallbackElement: <Loading />,
        children: [
            { index: true, element: <HomePage /> },
            {
                path: 'tournaments/:id',
                element: <TournamentLayout />,
                children: [
                    { index: true, element: <Navigate to="matches" replace /> },
                    { path: 'matches', element: <MatchesTab /> },
                    { path: 'players', element: <PlayersTab /> },
                    { path: 'teams', element: <TeamsTab /> },
                ],
            },
            {
                path: 'matches/:id',
                lazy: lazyPage(() => import('@/features/matches/MatchPage'), 'MatchPage'),
            },
            {
                path: 'teams/:id',
                lazy: lazyPage(() => import('@/features/teams/TeamPage'), 'TeamPage'),
            },
            {
                path: 'players/:id',
                lazy: lazyPage(() => import('@/features/players/PlayerPage'), 'PlayerPage'),
            },
            { path: 'rankings', element: <PlaceholderPage title="Rankingi" /> },
            {
                path: 'compare',
                lazy: lazyPage(() => import('@/features/compare/ComparePage'), 'ComparePage'),
            },
            { path: '*', element: <NotFoundPage /> },
        ],
    },
])
