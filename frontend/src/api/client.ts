import createClient from 'openapi-fetch'
import type { components, paths } from './generated/schema'

// Ścieżki w specyfikacji już zaczynają się od /api, a proxy Vite przekazuje je do backendu.
export const api = createClient<paths>({ baseUrl: '' })

export type Schemas = components['schemas']

export class ApiError extends Error {
    status: number

    constructor(message: string, status: number) {
        super(message)
        this.name = 'ApiError'
        this.status = status
    }
}

type ProblemDetail = { title?: string; detail?: string }

/** Zwraca dane albo rzuca ApiError z komunikatem z ProblemDetail ze Springa. */
export function unwrap<T>(res: {
    data?: T
    error?: unknown
    response: Response
}): T {
    if (res.data !== undefined && res.error === undefined) {
        return res.data
    }
    const problem = (res.error ?? {}) as ProblemDetail
    throw new ApiError(
        problem.detail ?? problem.title ?? `Błąd ${res.response.status}`,
        res.response.status,
    )
}