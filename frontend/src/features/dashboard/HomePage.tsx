import { paths } from '@/utils/paths'
import { Navigate } from 'react-router-dom'
import { useStoredGender } from '@/app/genderContext'
import { Empty, ErrorBox, Loading } from '@/components/ui/Status'
import { newestForGender } from '@/features/tournaments/catalog'
import { useTournamentCatalog } from '@/features/tournaments/useTournamentCatalog'

export function HomePage() {
    const { gender } = useStoredGender()
    const { data: catalog, isPending, error } = useTournamentCatalog()

    if (isPending) return <Loading />
    if (error) return <ErrorBox error={error} />

    const target =
        newestForGender(catalog, gender) ??
        newestForGender(catalog, gender === 'WOMEN' ? 'MEN' : 'WOMEN')

    if (!target) {
        return <Empty>Brak turniejów w bazie. Uruchom import w backendzie.</Empty>
    }

    return <Navigate to={paths.tournamentTab(target.id)} replace />
}