export type CompetitionKey = 'VNL' | 'WCH' | 'OG' | 'OTHER'

export const competitionLabels: Record<CompetitionKey, string> = {
    WCH: 'Mistrzostwa Świata',
    OG: 'Igrzyska Olimpijskie',
    VNL: 'Liga Narodów',
    OTHER: 'Pozostałe turnieje',
}

// Kolejność w menu głównym.
export const competitionOrder: CompetitionKey[] = ['WCH', 'OG', 'VNL', 'OTHER']

// API nie zwraca rodzaju turnieju, więc rozpoznajemy go po nazwie.
export function getCompetition(name: string): CompetitionKey {
    const n = name.toLowerCase()
    if (n.includes('nations league')) return 'VNL'
    if (n.includes('olympic')) return 'OG'
    if (n.includes('world championship')) return 'WCH'
    return 'OTHER'
}