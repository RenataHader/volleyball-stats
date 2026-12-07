import { parseId } from '@/utils/ids'
import {NavLink, Outlet, useLocation, useNavigate, useParams,} from 'react-router-dom'
import { Empty, ErrorBox, Loading } from '@/components/ui/Status'
import { genderGenitive, playersTabLabel } from '@/utils/labels'
import { editionsOf } from './catalog'
import { competitionLabels } from './competition'
import { useTournamentCatalog } from './useTournamentCatalog'

export function TournamentLayout() {
    const { id } = useParams()
    const { data: catalog, isPending, error } = useTournamentCatalog()
    const navigate = useNavigate()
    const { pathname, search } = useLocation()

    if (isPending) return <Loading />
    if (error) return <ErrorBox error={error} />

    const tournament = catalog.find((t) => t.id === parseId(id))
    if (!tournament) return <Empty>Nie znaleziono turnieju.</Empty>

    const editions = editionsOf(catalog, tournament)

    const title =
        tournament.competition === 'OTHER' || !tournament.gender
            ? tournament.name
            : `${competitionLabels[tournament.competition]} ${genderGenitive[tournament.gender]}`

    const tabs = [
        { to: 'matches', label: 'Mecze' },
        {
            to: 'players',
            label: tournament.gender ? playersTabLabel[tournament.gender] : 'Zawodnicy',
        },
        { to: 'teams', label: 'Drużyny' },
    ]

    // Zmiana edycji zostawia aktywną zakładkę (podmieniamy tylko id w adresie).
    function changeEdition(newId: string) {
        navigate({
            pathname: pathname.replace(/^\/tournaments\/\d+/, `/tournaments/${newId}`),
            search,
        })
    }

    return (
        <div>
            <div className="mb-6 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
                <h1 className="text-2xl font-bold sm:text-3xl">{title}</h1>
                <select
                    value={tournament.id}
                    onChange={(e) => changeEdition(e.target.value)}
                    className="rounded border border-slate-300 bg-white px-3 py-2"
                >
                    {editions.map((e) => (
                        <option key={e.id} value={e.id}>
                            Edycja {e.season}
                        </option>
                    ))}
                </select>
            </div>

            <nav className="mb-6 flex gap-6 overflow-x-auto whitespace-nowrap border-b border-slate-300">
                {tabs.map((tab) => (
                    <NavLink
                        key={tab.to}
                        to={tab.to}
                        className={({ isActive }) =>
                            `-mb-px border-b-4 pb-2 ${
                                isActive
                                    ? 'border-orange-500 font-bold text-slate-900'
                                    : 'border-transparent text-slate-600 hover:text-slate-900'
                            }`
                        }
                    >
                        {tab.label}
                    </NavLink>
                ))}
            </nav>

            <Outlet />
        </div>
    )
}