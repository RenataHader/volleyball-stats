import { flagUrl } from '@/utils/countries'

export function Flag({ countryCode }: { countryCode?: string | null }) {
    const url = flagUrl(countryCode)

    if (!url) {
        return (
            <span className="inline-flex h-5 w-8 shrink-0 items-center justify-center rounded-sm bg-slate-200 text-[10px] font-semibold text-slate-600">
        {countryCode ?? '?'}
      </span>
        )
    }

    return (
        <img
            src={url}
            alt={countryCode ?? ''}
            loading="lazy"
            className="h-5 w-8 shrink-0 rounded-sm border border-slate-200 object-cover"
        />
    )
}