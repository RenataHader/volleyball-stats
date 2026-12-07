import { paths } from '@/utils/paths'
import { Link } from 'react-router-dom'
import { Flag } from '@/components/ui/Flag'
import type { MatchRowData, SideView } from './matchRows'

function TeamLine({ side, won }: { side: SideView; won: boolean }) {
    return (
        <div className="flex items-center gap-3">
            <Flag countryCode={side.countryCode} />
            <span className={`min-w-0 flex-1 truncate ${won ? 'font-bold' : ''}`}>
        {side.name}
      </span>
            <span className={`text-lg tabular-nums ${won ? 'font-bold' : ''}`}>
        {side.setsWon ?? '–'}
      </span>
        </div>
    )
}

export function MatchRow({ match }: { match: MatchRowData }) {
    const { team1, team2 } = match
    const s1 = team1.setsWon
    const s2 = team2.setsWon
    const hasScore = s1 !== null && s2 !== null
    const team1Won = hasScore && s1 > s2
    const team2Won = hasScore && s2 > s1

    return (
        <Link
            to={paths.match(match.id)}
            className="block border-b border-slate-100 bg-white px-4 py-3 last:border-b-0 hover:bg-slate-50"
        >
            {/* Komputer: nazwa, flaga, wynik, flaga, nazwa */}
            <div className="hidden items-center gap-3 md:grid md:grid-cols-[minmax(0,1fr)_2rem_4.5rem_2rem_minmax(0,1fr)_1rem]">
        <span className={`truncate text-right ${team1Won ? 'font-bold' : ''}`}>
          {team1.name}
        </span>
                <Flag countryCode={team1.countryCode} />
                <span className="text-center text-xl font-bold tabular-nums">
          {hasScore ? `${s1}:${s2}` : '–'}
        </span>
                <Flag countryCode={team2.countryCode} />
                <span className={`truncate ${team2Won ? 'font-bold' : ''}`}>
          {team2.name}
        </span>
                <span className="text-slate-400">›</span>
            </div>

            {/* Telefon: dwie linie, po jednej na reprezentację */}
            <div className="flex items-center gap-3 md:hidden">
                <div className="min-w-0 flex-1 space-y-2">
                    <TeamLine side={team1} won={team1Won} />
                    <TeamLine side={team2} won={team2Won} />
                </div>
                <span className="text-slate-400">›</span>
            </div>
        </Link>
    )
}