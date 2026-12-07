import { Link } from 'react-router-dom'

export function NotFoundPage() {
    return (
        <div>
            <h1 className="text-2xl font-bold">404 – nie znaleziono strony</h1>
            <Link to="/" className="mt-2 inline-block text-blue-700 underline">
                Wróć na start
            </Link>
        </div>
    )
}