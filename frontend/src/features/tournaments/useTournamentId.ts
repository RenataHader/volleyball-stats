import { useParams } from 'react-router-dom'
import { parseId } from '@/utils/ids'

/**
 * Id turnieju z adresu zakładek /tournaments/:id/*. TournamentLayout renderuje zakładki dopiero
 * po sprawdzeniu, że turniej istnieje, więc tutaj id jest zawsze poprawne.
 */
export function useTournamentId(): number {
    const id = parseId(useParams().id)

    if (id === undefined) {
        throw new Error('Zakładka turnieju otwarta bez poprawnego id w adresie')
    }

    return id
}
