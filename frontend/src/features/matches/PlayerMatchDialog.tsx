import { personName } from '@/utils/format'
import { paths } from '@/utils/paths'
import { Dialog } from '@/components/ui/Dialog'
import { PlayerProfileCard } from '@/features/players/PlayerProfileCard'
import { PlayerStatsGrid } from '@/features/players/PlayerStatsGrid'
import { positionLabel, type Gender } from '@/utils/labels'
import type { PlayerLine } from './statLines'

/** Okno ze statystykami zawodnika z jednego meczu; link prowadzi do pełnego profilu. */
export function PlayerMatchDialog({
                                      player,
                                      teamId,
                                      teamName,
                                      countryCode,
                                      matchId,
                                      tournamentId,
                                      matchDate,
                                      gender,
                                      onClose,
                                      setNumber = null
                                  }: {
    player: PlayerLine
    teamId: number | null
    teamName: string
    countryCode: string | null
    matchId: number
    tournamentId: number | null
    matchDate: Date | null
    gender: Gender | null
    onClose: () => void
    setNumber?: number | null
}) {
    const fullName = personName(player)
    const scopeLabel = setNumber === null
        ? 'Statystyki z tego meczu'
        : `Statystyki z ${setNumber}. seta`

    return (
        <Dialog label={`${scopeLabel} — ${fullName}`} onClose={onClose}>

            <div className="p-2 sm:p-4">
                <PlayerProfileCard
                    playerId={player.playerId}
                    tournamentId={tournamentId ?? undefined}
                    teamId={teamId ?? undefined}
                    name={fullName}
                    profileTo={paths.player(player.playerId, { tournamentId, matchId, setNumber })}
                    countryCode={countryCode}
                    teamName={teamName}
                    positionText={positionLabel(player.position, gender)}
                    shirtNumber={player.shirtNumber}
                    ageDate={matchDate}
                    hint={{ matchId, tournamentId: tournamentId ?? undefined }}
                    headerActions={
                        <button
                            type="button"
                            onClick={onClose}
                            aria-label="Zamknij okno statystyk"
                            className="inline-flex h-8 w-8 translate-x-7 -translate-y-7 items-center justify-center rounded-full text-2xl leading-none text-slate-600 hover:bg-slate-100"
                        >
                            <span aria-hidden="true">×</span>
                        </button>
                    }
                >
                    <h3 className="mb-2 font-semibold">{scopeLabel}</h3>
                    <PlayerStatsGrid line={player} />
                </PlayerProfileCard>
            </div>
        </Dialog>
    )
}