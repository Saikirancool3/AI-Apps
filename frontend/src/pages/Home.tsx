import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { watchlistApi, type WatchlistItem } from '../api/client';
import { Star } from 'lucide-react';

const POPULAR = ['AAPL', 'MSFT', 'NVDA', 'TSLA', 'AMZN', 'GOOGL', 'META', 'NFLX'];

export default function Home() {
  const [watchlist, setWatchlist] = useState<WatchlistItem[]>([]);

  useEffect(() => {
    watchlistApi.list().then(setWatchlist).catch(() => {});
  }, []);

  return (
    <div className="mx-auto max-w-6xl px-6 py-16">
      <div className="text-center">
        <h1 className="text-4xl font-semibold text-white sm:text-5xl">
          Know a company before you invest.
        </h1>
        <p className="mx-auto mt-4 max-w-xl text-gray-400">
          Financials, news, and an AI-generated investment thesis for any NASDAQ or NYSE
          company — in one place, without the spreadsheet.
        </p>
      </div>

      <div className="mt-12">
        <h2 className="mb-3 text-sm font-medium uppercase tracking-wide text-gray-500">
          Popular
        </h2>
        <div className="flex flex-wrap gap-2">
          {POPULAR.map((symbol) => (
            <Link
              key={symbol}
              to={`/company/${symbol}`}
              className="rounded-full border border-white/10 bg-white/5 px-4 py-2 text-sm text-white hover:border-violet-400/50 hover:bg-white/10"
            >
              {symbol}
            </Link>
          ))}
        </div>
      </div>

      {watchlist.length > 0 && (
        <div className="mt-12">
          <div className="mb-3 flex items-center gap-2 text-sm font-medium uppercase tracking-wide text-gray-500">
            <Star className="h-4 w-4" /> Your Watchlist
          </div>
          <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
            {watchlist.map((w) => (
              <Link
                key={w.ticker}
                to={`/company/${w.ticker}`}
                className="rounded-lg border border-white/10 bg-white/[0.03] p-4 hover:border-violet-400/40"
              >
                <div className="font-semibold text-white">{w.ticker}</div>
                {w.companyName && (
                  <div className="mt-1 truncate text-xs text-gray-500">{w.companyName}</div>
                )}
              </Link>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
