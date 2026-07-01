import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { companyApi, watchlistApi, type CompanyOverview, type WatchlistItem } from '../api/client';
import { Trash2, Star } from 'lucide-react';
import { formatCompact, formatCurrency, formatPercent } from '../utils/format';
import Skeleton from '../components/Skeleton';

interface Row extends WatchlistItem {
  overview?: CompanyOverview;
  overviewFailed?: boolean;
}

export default function Watchlist() {
  const [rows, setRows] = useState<Row[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let cancelled = false;
    watchlistApi
      .list()
      .then(async (items) => {
        if (cancelled) return;
        setRows(items);
        setLoading(false);
        for (const item of items) {
          try {
            const overview = await companyApi.overview(item.ticker);
            if (cancelled) return;
            setRows((prev) =>
              prev.map((r) => (r.ticker === item.ticker ? { ...r, overview } : r)),
            );
          } catch {
            if (cancelled) return;
            setRows((prev) =>
              prev.map((r) => (r.ticker === item.ticker ? { ...r, overviewFailed: true } : r)),
            );
          }
        }
      })
      .catch(() => !cancelled && setLoading(false));
    return () => {
      cancelled = true;
    };
  }, []);

  async function remove(ticker: string) {
    setRows((prev) => prev.filter((i) => i.ticker !== ticker));
    try {
      await watchlistApi.remove(ticker);
    } catch {
      watchlistApi.list().then(setRows);
    }
  }

  return (
    <div className="mx-auto max-w-6xl px-6 py-10">
      <div className="mb-6 flex items-center gap-2">
        <Star className="h-5 w-5 text-violet-400" />
        <h1 className="text-xl font-semibold text-white">Your Watchlist</h1>
      </div>

      {loading && (
        <div className="space-y-2">
          {Array.from({ length: 3 }).map((_, i) => (
            <Skeleton key={i} className="h-16 w-full" />
          ))}
        </div>
      )}

      {!loading && rows.length === 0 && (
        <p className="text-sm text-gray-500">
          Nothing here yet. Search for a company and add it to your watchlist.
        </p>
      )}

      <div className="overflow-hidden rounded-xl border border-white/10">
        {rows.map((item, i) => {
          const ov = item.overview;
          const positive = ov ? ov.change >= 0 : undefined;
          return (
            <div
              key={item.ticker}
              className={
                'flex items-center gap-4 bg-white/[0.03] p-4' +
                (i !== rows.length - 1 ? ' border-b border-white/10' : '')
              }
            >
              <Link to={`/company/${item.ticker}`} className="flex flex-1 items-center gap-3">
                {ov?.logoUrl && (
                  <img
                    src={ov.logoUrl}
                    alt=""
                    className="h-9 w-9 rounded-lg bg-white/5 object-contain p-1"
                  />
                )}
                <div>
                  <div className="font-medium text-white">{item.ticker}</div>
                  <div className="text-sm text-gray-500">
                    {ov?.name ?? item.companyName ?? ' '}
                  </div>
                </div>
              </Link>

              <div className="hidden text-right sm:block">
                <div className="text-xs uppercase tracking-wide text-gray-500">Market Cap</div>
                <div className="text-sm text-white">{ov ? formatCompact(ov.marketCap) : '—'}</div>
              </div>

              <div className="hidden text-right sm:block">
                <div className="text-xs uppercase tracking-wide text-gray-500">Rev Growth</div>
                <div className="text-sm text-white">
                  {ov ? formatPercent(ov.revenueGrowthYoy) : '—'}
                </div>
              </div>

              <div className="w-28 text-right">
                {item.overviewFailed && <div className="text-sm text-gray-600">—</div>}
                {ov && (
                  <>
                    <div className="font-medium text-white">{formatCurrency(ov.price)}</div>
                    <div className={'text-sm ' + (positive ? 'text-emerald-400' : 'text-rose-400')}>
                      {positive ? '+' : ''}
                      {formatPercent(ov.changePercent)}
                    </div>
                  </>
                )}
                {!ov && !item.overviewFailed && (
                  <div className="text-sm text-gray-600">Loading…</div>
                )}
              </div>

              <button
                onClick={() => remove(item.ticker)}
                className="rounded-lg p-2 text-gray-500 hover:bg-white/5 hover:text-rose-400"
                aria-label={`Remove ${item.ticker}`}
              >
                <Trash2 className="h-4 w-4" />
              </button>
            </div>
          );
        })}
      </div>
    </div>
  );
}
