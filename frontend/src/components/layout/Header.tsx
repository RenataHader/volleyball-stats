import { paths } from '@/utils/paths'
import { useState } from 'react'
import { Link, useLocation, useMatch, useNavigate } from 'react-router-dom'
import { CompetitionNav } from './CompetitionNav'
import { useStoredGender } from '@/app/genderContext'
import { counterpart, latestFor, newestForGender } from '@/features/tournaments/catalog'
import { competitionOrder } from '@/features/tournaments/competition'
import { useCurrentTournament } from '@/features/tournaments/useCurrentTournament'
import { useTournamentCatalog } from '@/features/tournaments/useTournamentCatalog'
import type { Gender } from '@/utils/labels'
import { GenderToggle } from './GenderToggle'
import { useCompare } from '@/features/compare/compareContext'

export function Header() {
    const { gender: stored, setGender } = useStoredGender()
    const { clear: clearComparison } = useCompare()
    const { data: catalog } = useTournamentCatalog()
    const current = useCurrentTournament()
    const navigate = useNavigate()
    const { search } = useLocation()
    const currentTab = useMatch('/tournaments/:id/:tab')?.params.tab
    const isComparePage = useMatch('/compare') !== null

    function tournamentUrl(tournamentId: number) {
        if (currentTab === 'players' || currentTab === 'teams') {
            return `${paths.tournamentTab(tournamentId, currentTab)}${search}`
        }

        return paths.tournamentTab(tournamentId)
    }

    const [open, setOpen] = useState(false)

    const active: Gender = current?.gender ?? stored

    // Tylko te turnieje, które faktycznie są w bazie dla wybranej płci.
    const items = competitionOrder.flatMap((key) => {
        const tournament = catalog ? latestFor(catalog, active, key) : undefined
        return tournament ? [{ key, tournament }] : []
    })

    function switchGender(next: typeof stored) {
        setOpen(false)
        if (next === active) return

        setGender(next)
        clearComparison()

        if (isComparePage) {
            if (new URLSearchParams(search).get('scope') === 'match') {
                navigate('/compare', { replace: true })
            }
            return
        }

        if (!catalog) return
        const target =
            (current ? counterpart(catalog, current, next) : undefined) ??
            newestForGender(catalog, next)

        navigate(target ? tournamentUrl(target.id) : '/')
    }

    return (
        <header className="bg-slate-900 text-white">
            <div className="mx-auto flex max-w-7xl items-center justify-between gap-4 px-4 py-3">
                <Link
                    to="/"
                    className="flex shrink-0 items-center gap-2 text-xl font-bold md:text-2xl"
                >
                    <img src="/logo.png" alt="" className="h-8 w-8 md:h-9 md:w-9" />
                    Siatkówka
                </Link>

                {/* Menu na komputerze */}
                <nav className="hidden md:block" aria-label="Turnieje">
                    <CompetitionNav
                        items={items}
                        activeKey={current?.competition}
                        urlFor={tournamentUrl}
                        variant="bar"
                    />
                </nav>

                <div className="hidden md:block">
                    <GenderToggle active={active} onSelect={switchGender} />
                </div>

                {/* Hamburger na telefonie */}
                <button
                    type="button"
                    className="rounded border border-white/40 px-3 py-2 text-lg leading-none md:hidden"
                    aria-expanded={open}
                    aria-controls="mobile-menu"
                    aria-label={open ? 'Zamknij menu' : 'Otwórz menu'}
                    onClick={() => setOpen((o) => !o)}
                >
                    {open ? '✕' : '☰'}
                </button>
            </div>

            {open && (
                <div
                    id="mobile-menu"
                    className="border-t border-white/10 px-4 pb-4 md:hidden"
                >
                    <div className="py-3">
                        <GenderToggle active={active} onSelect={switchGender} />
                    </div>
                    <CompetitionNav
                        items={items}
                        activeKey={current?.competition}
                        urlFor={tournamentUrl}
                        variant="list"
                        onNavigate={() => setOpen(false)}
                    />
                </div>
            )}
        </header>
    )
}