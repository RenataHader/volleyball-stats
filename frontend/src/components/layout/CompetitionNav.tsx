import { Link } from 'react-router-dom'
import type { Tournament } from '@/features/tournaments/catalog'
import { competitionLabels, type CompetitionKey } from '@/features/tournaments/competition'

type Item = { key: CompetitionKey; tournament: Tournament }

type Props = {
    items: Item[]
    activeKey: CompetitionKey | undefined
    urlFor: (tournamentId: number) => string
    /** bar = poziome menu na komputerze, list = pionowa lista w menu telefonu */
    variant: 'bar' | 'list'
    onNavigate?: () => void
}

const styles = {
    bar: {
        list: 'flex gap-6',
        link: 'block border-b-4 py-2',
        active: 'border-orange-500 font-bold text-white',
        idle: 'border-transparent text-slate-300 hover:text-white',
    },
    list: {
        list: 'flex flex-col gap-1',
        link: 'block rounded px-3 py-3',
        active: 'bg-white/10 font-bold',
        idle: 'text-slate-200 hover:bg-white/5',
    },
} as const

/** Lista rodzajów turniejów; ten sam kod dla menu na komputerze i na telefonie. */
export function CompetitionNav({ items, activeKey, urlFor, variant, onNavigate }: Props) {
    const style = styles[variant]

    return (
        <ul className={style.list}>
            {items.map(({ key, tournament }) => (
                <li key={key}>
                    <Link
                        to={urlFor(tournament.id)}
                        onClick={onNavigate}
                        className={`${style.link} ${activeKey === key ? style.active : style.idle}`}
                    >
                        {competitionLabels[key]}
                    </Link>
                </li>
            ))}
        </ul>
    )
}
