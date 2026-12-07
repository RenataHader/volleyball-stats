const FIVB_TO_ISO2: Record<string, string> = {
    ALG: 'dz', ARG: 'ar', AUS: 'au', AUT: 'at', AZE: 'az', BEL: 'be', BIH: 'ba',
    BLR: 'by', BRA: 'br', BUL: 'bg', CAN: 'ca', CHI: 'cl', CHN: 'cn', CMR: 'cm',
    COL: 'co', CRO: 'hr', CUB: 'cu', CYP: 'cy', CZE: 'cz', DEN: 'dk', DOM: 'do',
    EGY: 'eg', ESP: 'es', EST: 'ee', FIN: 'fi', FRA: 'fr', GBR: 'gb', GER: 'de',
    GRE: 'gr', HKG: 'hk', HUN: 'hu', IND: 'in', IRI: 'ir', IRQ: 'iq', ISR: 'il',
    ITA: 'it', JPN: 'jp', KAZ: 'kz', KEN: 'ke', KOR: 'kr', LAT: 'lv', LTU: 'lt',
    MEX: 'mx', MNE: 'me', NED: 'nl', NOR: 'no', PAN: 'pa', PER: 'pe', PHI: 'ph',
    POL: 'pl', POR: 'pt', PUR: 'pr', QAT: 'qa', ROU: 'ro', RUS: 'ru', SLO: 'si',
    SRB: 'rs', SVK: 'sk', SWE: 'se', SUI: 'ch', THA: 'th', TPE: 'tw', TTO: 'tt',
    TUN: 'tn', TUR: 'tr', UKR: 'ua', USA: 'us', UZB: 'uz', VEN: 've', VIE: 'vn',
}

export function flagUrl(countryCode: string | null | undefined): string | null {
    if (!countryCode) return null
    const iso = FIVB_TO_ISO2[countryCode.toUpperCase()]
    return iso ? `https://flagcdn.com/w40/${iso}.png` : null
}