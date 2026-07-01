import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  paperTradingApi,
  type Portfolio,
  type Trade,
  type TradeSide,
} from '../api/client';
import { formatCurrency, formatPercent } from '../utils/format';
import { GraduationCap, Loader2, RotateCcw, Sparkles } from 'lucide-react';
import Skeleton from '../components/Skeleton';

export default function PaperTrading() {
  const [portfolio, setPortfolio] = useState<Portfolio | null>(null);
  const [trades, setTrades] = useState<Trade[]>([]);
  const [loading, setLoading] = useState(true);

  const [ticker, setTicker] = useState('');
  const [side, setSide] = useState<TradeSide>('BUY');
  const [quantity, setQuantity] = useState('1');
  const [tradeError, setTradeError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);

  const [analyses, setAnalyses] = useState<Record<string, { text?: string; error?: string; loading?: boolean }>>({});

  async function refresh() {
    const [p, t] = await Promise.all([paperTradingApi.portfolio(), paperTradingApi.trades()]);
    setPortfolio(p);
    setTrades(t);
  }

  useEffect(() => {
    refresh().finally(() => setLoading(false));
  }, []);

  async function submitTrade(e: React.FormEvent) {
    e.preventDefault();
    setTradeError(null);
    const qty = Number(quantity);
    if (!ticker.trim() || !Number.isFinite(qty) || qty <= 0) {
      setTradeError('Enter a valid ticker and quantity.');
      return;
    }
    setSubmitting(true);
    try {
      await paperTradingApi.trade(ticker.trim().toUpperCase(), side, qty);
      setTicker('');
      setQuantity('1');
      await refresh();
    } catch (err) {
      setTradeError(err instanceof Error ? err.message : 'Trade failed.');
    } finally {
      setSubmitting(false);
    }
  }

  async function resetPortfolio() {
    setLoading(true);
    await paperTradingApi.reset();
    setAnalyses({});
    await refresh();
    setLoading(false);
  }

  async function getAnalysis(tradeId: string) {
    setAnalyses((prev) => ({ ...prev, [tradeId]: { loading: true } }));
    try {
      const res = await paperTradingApi.analysis(tradeId);
      setAnalyses((prev) => ({ ...prev, [tradeId]: { text: res.analysisText } }));
    } catch {
      setAnalyses((prev) => ({
        ...prev,
        [tradeId]: {
          error:
            'Could not generate analysis right now. This usually means the AI service needs an Anthropic API key configured.',
        },
      }));
    }
  }

  if (loading || !portfolio) {
    return (
      <div className="mx-auto max-w-6xl px-6 py-10">
        <Skeleton className="h-24 w-full" />
      </div>
    );
  }

  const totalPositive = portfolio.totalPnl >= 0;

  return (
    <div className="mx-auto max-w-6xl px-6 py-10">
      <div className="mb-6 flex items-center justify-between">
        <div className="flex items-center gap-2">
          <GraduationCap className="h-5 w-5 text-violet-400" />
          <h1 className="text-xl font-semibold text-white">Learning Mode — Paper Trading</h1>
        </div>
        <button
          onClick={resetPortfolio}
          className="flex items-center gap-2 rounded-lg border border-white/10 bg-white/5 px-3 py-2 text-sm text-gray-400 hover:text-white"
        >
          <RotateCcw className="h-3.5 w-3.5" /> Reset Portfolio
        </button>
      </div>

      <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
        <div className="rounded-xl border border-white/10 bg-white/[0.03] p-4">
          <div className="text-xs uppercase tracking-wide text-gray-500">Cash</div>
          <div className="mt-1 text-xl font-semibold text-white">{formatCurrency(portfolio.cash)}</div>
        </div>
        <div className="rounded-xl border border-white/10 bg-white/[0.03] p-4">
          <div className="text-xs uppercase tracking-wide text-gray-500">Positions Value</div>
          <div className="mt-1 text-xl font-semibold text-white">
            {formatCurrency(portfolio.positionsValue)}
          </div>
        </div>
        <div className="rounded-xl border border-white/10 bg-white/[0.03] p-4">
          <div className="text-xs uppercase tracking-wide text-gray-500">Total Value</div>
          <div className="mt-1 text-xl font-semibold text-white">
            {formatCurrency(portfolio.totalValue)}
          </div>
        </div>
        <div className="rounded-xl border border-white/10 bg-white/[0.03] p-4">
          <div className="text-xs uppercase tracking-wide text-gray-500">Total P/L</div>
          <div
            className={'mt-1 text-xl font-semibold ' + (totalPositive ? 'text-emerald-400' : 'text-rose-400')}
          >
            {formatCurrency(portfolio.totalPnl)} ({formatPercent(portfolio.totalPnlPct)})
          </div>
        </div>
      </div>

      <div className="mt-8 grid gap-8 lg:grid-cols-3">
        <div className="lg:col-span-2 space-y-8">
          <div>
            <h2 className="mb-3 text-sm font-medium uppercase tracking-wide text-gray-500">
              Positions
            </h2>
            {portfolio.positions.length === 0 && (
              <p className="text-sm text-gray-500">No open positions. Place a trade to get started.</p>
            )}
            <div className="space-y-2">
              {portfolio.positions.map((p) => {
                const positive = p.unrealizedPnl >= 0;
                return (
                  <Link
                    key={p.ticker}
                    to={`/company/${p.ticker}`}
                    className="flex items-center justify-between rounded-lg border border-white/10 bg-white/[0.03] p-4 hover:border-violet-400/30"
                  >
                    <div>
                      <div className="font-medium text-white">{p.ticker}</div>
                      <div className="text-sm text-gray-500">
                        {p.quantity} sh @ {formatCurrency(p.avgCost)} avg
                      </div>
                    </div>
                    <div className="text-right">
                      <div className="text-white">{formatCurrency(p.marketValue)}</div>
                      <div className={positive ? 'text-emerald-400' : 'text-rose-400'}>
                        {formatCurrency(p.unrealizedPnl)} ({formatPercent(p.unrealizedPnlPct)})
                      </div>
                    </div>
                  </Link>
                );
              })}
            </div>
          </div>

          <div>
            <h2 className="mb-3 text-sm font-medium uppercase tracking-wide text-gray-500">
              Trade History
            </h2>
            {trades.length === 0 && <p className="text-sm text-gray-500">No trades yet.</p>}
            <div className="space-y-2">
              {trades.map((t) => {
                const analysis = analyses[t.id];
                return (
                  <div key={t.id} className="rounded-lg border border-white/10 bg-white/[0.03] p-4">
                    <div className="flex items-center justify-between">
                      <div>
                        <span
                          className={
                            'mr-2 rounded px-1.5 py-0.5 text-xs font-medium ' +
                            (t.side === 'BUY'
                              ? 'bg-emerald-400/10 text-emerald-400'
                              : 'bg-rose-400/10 text-rose-400')
                          }
                        >
                          {t.side}
                        </span>
                        <span className="font-medium text-white">{t.ticker}</span>
                        <span className="ml-2 text-sm text-gray-500">
                          {t.quantity} sh @ {formatCurrency(t.price)}
                        </span>
                      </div>
                      <span className="text-xs text-gray-600">
                        {new Date(t.executedAt).toLocaleString()}
                      </span>
                    </div>

                    {!analysis && (
                      <button
                        onClick={() => getAnalysis(t.id)}
                        className="mt-3 flex items-center gap-1.5 text-xs font-medium text-violet-400 hover:text-violet-300"
                      >
                        <Sparkles className="h-3.5 w-3.5" /> Why did this happen?
                      </button>
                    )}
                    {analysis?.loading && (
                      <div className="mt-3 flex items-center gap-2 text-xs text-gray-500">
                        <Loader2 className="h-3.5 w-3.5 animate-spin" /> Analyzing…
                      </div>
                    )}
                    {analysis?.error && (
                      <p className="mt-3 text-xs text-rose-400">{analysis.error}</p>
                    )}
                    {analysis?.text && (
                      <p className="mt-3 whitespace-pre-wrap text-sm leading-relaxed text-gray-300">
                        {analysis.text}
                      </p>
                    )}
                  </div>
                );
              })}
            </div>
          </div>
        </div>

        <div>
          <h2 className="mb-3 text-sm font-medium uppercase tracking-wide text-gray-500">
            Place a Trade
          </h2>
          <form
            onSubmit={submitTrade}
            className="space-y-3 rounded-xl border border-white/10 bg-white/[0.03] p-4"
          >
            <div>
              <label className="mb-1 block text-xs text-gray-500">Ticker</label>
              <input
                value={ticker}
                onChange={(e) => setTicker(e.target.value)}
                placeholder="AAPL"
                className="w-full rounded-lg border border-white/10 bg-white/5 px-3 py-2 text-sm text-white outline-none focus:border-violet-400/60"
              />
            </div>
            <div className="flex gap-2">
              <button
                type="button"
                onClick={() => setSide('BUY')}
                className={
                  'flex-1 rounded-lg border px-3 py-2 text-sm font-medium ' +
                  (side === 'BUY'
                    ? 'border-emerald-400/50 bg-emerald-400/10 text-emerald-400'
                    : 'border-white/10 bg-white/5 text-gray-400')
                }
              >
                Buy
              </button>
              <button
                type="button"
                onClick={() => setSide('SELL')}
                className={
                  'flex-1 rounded-lg border px-3 py-2 text-sm font-medium ' +
                  (side === 'SELL'
                    ? 'border-rose-400/50 bg-rose-400/10 text-rose-400'
                    : 'border-white/10 bg-white/5 text-gray-400')
                }
              >
                Sell
              </button>
            </div>
            <div>
              <label className="mb-1 block text-xs text-gray-500">Quantity</label>
              <input
                type="number"
                min="0"
                step="any"
                value={quantity}
                onChange={(e) => setQuantity(e.target.value)}
                className="w-full rounded-lg border border-white/10 bg-white/5 px-3 py-2 text-sm text-white outline-none focus:border-violet-400/60"
              />
            </div>
            {tradeError && <p className="text-xs text-rose-400">{tradeError}</p>}
            <button
              type="submit"
              disabled={submitting}
              className="w-full rounded-lg bg-violet-500 px-4 py-2 text-sm font-medium text-white hover:bg-violet-400 disabled:opacity-50"
            >
              {submitting ? 'Placing…' : `Place ${side === 'BUY' ? 'Buy' : 'Sell'} Order`}
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
