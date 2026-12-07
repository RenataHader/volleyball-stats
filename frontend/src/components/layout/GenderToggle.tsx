import { genderButtonLabel, type Gender } from '@/utils/labels'

const genders: Gender[] = ['WOMEN', 'MEN']

type Props = {
    active: Gender
    onSelect: (gender: Gender) => void
}

export function GenderToggle({ active, onSelect }: Props) {
    return (
        <div className="flex gap-2">
            {genders.map((g) => (
                <button
                    key={g}
                    type="button"
                    onClick={() => onSelect(g)}
                    className={`flex-1 rounded-md border px-4 py-2 text-sm font-semibold md:flex-none ${
                        active === g
                            ? 'border-orange-500 bg-orange-500 text-white'
                            : 'border-white/70 text-white hover:bg-white/10'
                    }`}
                >
                    {genderButtonLabel[g]}
                </button>
            ))}
        </div>
    )
}