/** Dodatnia liczba całkowita z tekstu (parametr adresu); undefined dla wszystkiego innego. */
export function parseId(value: string | null | undefined): number | undefined {
    if (!value || !/^\d+$/.test(value)) return undefined

    const id = Number(value)
    return Number.isSafeInteger(id) && id > 0 ? id : undefined
}
