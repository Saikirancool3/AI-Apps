import { Link } from 'react-router-dom';

export default function NotFound() {
  return (
    <div className="mx-auto max-w-6xl px-6 py-24 text-center">
      <h1 className="text-2xl font-semibold text-white">Page not found</h1>
      <p className="mt-2 text-gray-500">That page doesn't exist.</p>
      <Link
        to="/"
        className="mt-6 inline-block rounded-lg bg-violet-500 px-4 py-2 text-sm font-medium text-white hover:bg-violet-400"
      >
        Back home
      </Link>
    </div>
  );
}
