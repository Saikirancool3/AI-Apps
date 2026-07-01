import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Search, LineChart } from 'lucide-react';
import { companyApi, type SearchResult } from '../api/client';

export default function Navbar() {
  const [query, setQuery] = useState('');
  const [results, setResults] = useState<SearchResult[]>([]);
  const [open, setOpen] = useState(false);
  const navigate = useNavigate();

  async function handleChange(value: string) {
    setQuery(value);
    if (value.trim().length < 1) {
      setResults([]);
      setOpen(false);
      return;
    }
    try {
      const res = await companyApi.search(value);
      setResults(res.slice(0, 8));
      setOpen(true);
    } catch {
      setResults([]);
    }
  }

  function goTo(symbol: string) {
    setOpen(false);
    setQuery('');
    navigate(`/company/${symbol}`);
  }

  return (
    <header className="sticky top-0 z-20 border-b border-white/10 bg-[#0b0c10]/90 backdrop-blur">
      <div className="mx-auto flex max-w-6xl items-center gap-6 px-6 py-4">
        <Link to="/" className="flex items-center gap-2 font-semibold text-lg text-white">
          <LineChart className="h-6 w-6 text-violet-400" />
          StockLens
        </Link>

        <div className="relative flex-1 max-w-md">
          <div className="flex items-center gap-2 rounded-lg border border-white/10 bg-white/5 px-3 py-2 focus-within:border-violet-400/60">
            <Search className="h-4 w-4 text-gray-500" />
            <input
              value={query}
              onChange={(e) => handleChange(e.target.value)}
              onFocus={() => results.length > 0 && setOpen(true)}
              onBlur={() => setTimeout(() => setOpen(false), 150)}
              placeholder="Search AAPL, Apple, Tesla..."
              className="w-full bg-transparent text-sm text-white placeholder:text-gray-500 outline-none"
            />
          </div>
          {open && results.length > 0 && (
            <ul className="absolute mt-1 w-full overflow-hidden rounded-lg border border-white/10 bg-[#14151c] shadow-xl">
              {results.map((r, i) => (
                <li key={`${r.symbol}-${i}`}>
                  <button
                    onMouseDown={() => goTo(r.symbol)}
                    className="flex w-full items-center justify-between px-3 py-2 text-left text-sm hover:bg-white/5"
                  >
                    <span className="text-white">{r.name}</span>
                    <span className="text-gray-500">{r.symbol}</span>
                  </button>
                </li>
              ))}
            </ul>
          )}
        </div>

        <nav className="flex items-center gap-4 text-sm text-gray-400">
          <Link to="/paper-trading" className="hover:text-white">Learning Mode</Link>
          <Link to="/watchlist" className="hover:text-white">Watchlist</Link>
        </nav>
      </div>
    </header>
  );
}
