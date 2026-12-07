/** Wiek w latach na dany dzień (domyślnie dziś); birthDate w formacie RRRR-MM-DD. */
export function ageOn(birthDate: string | null, on: Date = new Date()): number | null {
    const match = birthDate ? /^(\d{4})-(\d{2})-(\d{2})/.exec(birthDate) : null
    if (!match) return null

    const [year, month, day] = [Number(match[1]), Number(match[2]), Number(match[3])]
    let age = on.getFullYear() - year
    const beforeBirthday =
        on.getMonth() + 1 < month || (on.getMonth() + 1 === month && on.getDate() < day)
    if (beforeBirthday) age--

    return age >= 0 ? age : null
}

/** „1 rok", „22 lata", „27 lat". */
export function yearsLabel(age: number): string {
    const lastTwo = age % 100
    const last = age % 10
    if (age === 1) return '1 rok'
    if (last >= 2 && last <= 4 && !(lastTwo >= 12 && lastTwo <= 14)) return `${age} lata`
    return `${age} lat`
}