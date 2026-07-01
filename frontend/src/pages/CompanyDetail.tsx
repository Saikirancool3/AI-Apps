import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import {
  companyApi,
  thesisApi,
  watchlistApi,
  type CompanyFinancials,
  type CompanyOverview,
  type NewsItem,
} from '../api/client';
import StatCard from '../components/StatCard';
import MarginsChart from '../components/MarginsChart';
import Skeleton from '../components/Skeleton';
import { formatCompact, formatCurrency, formatDate, formatPercent } from '../utils/format';
import { Sparkles, Star, ExternalLink, Loader2 } from 'lucide-react';

export default function CompanyDetail() {
  const { ticker = '' } = useParams();

  const [overview, setOverview] = useState<CompanyOverview | null>(null);
  const [financials, setFinancials] = useState<CompanyFinancials | null>(null);
  const [news, setNews] = useState<NewsItem[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [inWatchlist, setInWatchlist] = useState(false);
  const [watchlistBusy, setWatchlistBusy] = useState(false);

  const [thesis, setThesis] = useState<string | null>(null);
  const [thesisLoading, setThesisLoading] = useState(false);
  const [thesisError, setThesisError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError(null);
    setThesis(null);
    setThesisError(null);

    Promise.all([
      companyApi.overview(ticker),
      companyApi.financials(ticker),
      companyApi.news(ticker),
      watchlistApi.list(),
    ])
      .then(([ov, fin, n, watchlist]) => {
        if (cancelled) return;
        setOverview(ov);
        setFinancials(fin);
        setNews(n);
        setInWatchlist(watchlist.some((w) => w.ticker === ticker.toUpperCase()));
      })
      .catch(() => !cancelled && setError('Could not load data for this company.'))
      .finally(() => !cancelled && setLoading(false));

    return () => {
      cancelled = true;
    };
  }, [ticker]);

  async function toggleWatchlist() {
    if (!overview) return;
    setWatchlistBusy(true);
    try {
      if (inWatchlist) {
        await watchlistApi.remove(overview.ticker);
        setInWatchlist(false);
      } else {
        await watchlistApi.add(overview.ticker, overview.name);
        setInWatchlist(true);
      }
    } catch {
      // best-effort; leave state unchanged on failure
    } finally {
      setWatchlistBusy(false);
    }
  }

  async function generateThesis() {
    setThesisLoading(true);
    setThesisError(null);
    try {
      const res = await thesisApi.get(ticker);
      setThesis(res.thesisText);
    } catch {
      setThesisError(
        'Could not generate a thesis right now. This usually means the AI service needs an Anthropic API key configured.',
      );
    } finally {
      setThesisLoading(false);
    }
  }

  if (loading) {
    return (
      <div className="mx-auto max-w-6xl px-6 py-10">
        <div className="flex items-center gap-4">
          <Skeleton className="h-14 w-14" />
          <div className="space-y-2">
            <Skeleton className="h-6 w-48" />
            <Skeleton className="h-4 w-32" />
          </div>
        </div>
        <div className="mt-8 grid grid-cols-2 gap-3 sm:grid-cols-4">
          {Array.from({ length: 4 }).map((_, i) => (
            <Skeleton key={i} className="h-20" />
          ))}
        </div>
        <div className="mt-6 grid grid-cols-2 gap-3 sm:grid-cols-4">
          {Array.from({ length: 4 }).map((_, i) => (
            <Skeleton key={i} className="h-20" />
          ))}
        </div>
      </div>
    );
  }

  if (error || !overview || !financials) {
    return (
      <div className="mx-auto max-w-6xl px-6 py-24 text-center text-rose-400">
        {error ?? 'Company not found.'}
      </div>
    );
  }

  const positive = overview.change >= 0;

  return (
    <div className="mx-auto max-w-6xl px-6 py-10">
      <div className="flex flex-wrap items-start justify-between gap-4">
        <div className="flex items-center gap-4">
          {overview.logoUrl && (
            <img
              src={overview.logoUrl}
              alt={overview.name}
              className="h-14 w-14 rounded-xl bg-white/5 object-contain p-1"
            />
          )}
          <div>
            <h1 className="text-2xl font-semibold text-white">{overview.name}</h1>
            <p className="text-sm text-gray-500">
              {overview.ticker} · {overview.exchange} · {overview.sector}
            </p>
          </div>
        </div>

        <div className="flex items-center gap-4">
          <div className="text-right">
            <div className="text-2xl font-semibold text-white">
              {formatCurrency(overview.price)}
            </div>
            <div className={positive ? 'text-emerald-400' : 'text-rose-400'}>
              {positive ? '+' : ''}
              {overview.change.toFixed(2)} ({formatPercent(overview.changePercent)})
            </div>
          </div>
          <button
            onClick={toggleWatchlist}
            disabled={watchlistBusy}
            className={
              'flex items-center gap-2 rounded-lg border px-4 py-2 text-sm font-medium transition ' +
              (inWatchlist
                ? 'border-violet-400/50 bg-violet-400/10 text-violet-300'
                : 'border-white/10 bg-white/5 text-white hover:border-violet-400/40')
            }
          >
            <Star className={'h-4 w-4 ' + (inWatchlist ? 'fill-violet-300' : '')} />
            {inWatchlist ? 'In Watchlist' : 'Add to Watchlist'}
          </button>
        </div>
      </div>

      <div className="mt-8 grid grid-cols-2 gap-3 sm:grid-cols-4">
        <StatCard label="Market Cap" value={formatCompact(overview.marketCap)} />
        <StatCard label="P/E Ratio" value={overview.peRatio.toFixed(2)} />
        <StatCard label="EPS" value={formatCurrency(overview.eps)} />
        <StatCard
          label="Revenue Growth YoY"
          value={formatPercent(overview.revenueGrowthYoy)}
          positive={overview.revenueGrowthYoy >= 0}
        />
      </div>

      <div className="mt-6 grid gap-3 lg:grid-cols-3">
        <div className="rounded-xl border border-white/10 bg-white/[0.03] p-4 lg:col-span-2">
          <div className="mb-1 text-xs uppercase tracking-wide text-gray-500">Profitability</div>
          <MarginsChart financials={financials} />
        </div>
        <StatCard label="Revenue / Share" value={formatCurrency(financials.revenuePerShareTtm)} />
      </div>

      <div className="mt-10 grid gap-8 lg:grid-cols-3">
        <div className="lg:col-span-2">
          <h2 className="mb-3 text-sm font-medium uppercase tracking-wide text-gray-500">
            Recent News
          </h2>
          <div className="space-y-3">
            {news.length === 0 && (
              <p className="text-sm text-gray-500">No recent news available.</p>
            )}
            {news.slice(0, 10).map((item, i) => (
              <a
                key={i}
                href={item.url}
                target="_blank"
                rel="noreferrer"
                className="block rounded-lg border border-white/10 bg-white/[0.03] p-4 hover:border-violet-400/30"
              >
                <div className="flex items-start justify-between gap-3">
                  <h3 className="text-sm font-medium text-white">{item.headline}</h3>
                  <ExternalLink className="mt-0.5 h-3.5 w-3.5 shrink-0 text-gray-600" />
                </div>
                <p className="mt-1 line-clamp-2 text-sm text-gray-500">{item.summary}</p>
                <p className="mt-2 text-xs text-gray-600">
                  {item.source} · {formatDate(item.datetime)}
                </p>
              </a>
            ))}
          </div>
        </div>

        <div>
          <h2 className="mb-3 flex items-center gap-2 text-sm font-medium uppercase tracking-wide text-gray-500">
            <Sparkles className="h-4 w-4 text-violet-400" /> AI Investment Thesis
          </h2>
          <div className="rounded-lg border border-white/10 bg-white/[0.03] p-4">
            {!thesis && !thesisLoading && !thesisError && (
              <div>
                <p className="text-sm text-gray-500">
                  Generate a balanced, AI-written thesis covering growth, valuation, and risks.
                </p>
                <button
                  onClick={generateThesis}
                  className="mt-3 rounded-lg bg-violet-500 px-4 py-2 text-sm font-medium text-white hover:bg-violet-400"
                >
                  Generate Thesis
                </button>
              </div>
            )}
            {thesisLoading && (
              <div className="flex items-center gap-2 text-sm text-gray-400">
                <Loader2 className="h-4 w-4 animate-spin" /> Thinking…
              </div>
            )}
            {thesisError && (
              <p className="text-sm text-rose-400">{thesisError}</p>
            )}
            {thesis && (
              <p className="whitespace-pre-wrap text-sm leading-relaxed text-gray-300">
                {thesis}
              </p>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
