export interface SearchResult {
  symbol: string;
  name: string;
}

export interface CompanyOverview {
  ticker: string;
  name: string;
  exchange: string;
  sector: string;
  price: number;
  change: number;
  changePercent: number;
  marketCap: number;
  peRatio: number;
  eps: number;
  revenueTtm: number;
  revenueGrowthYoy: number;
  logoUrl: string;
}

export interface CompanyFinancials {
  ticker: string;
  grossMarginPct: number;
  netMarginPct: number;
  returnOnEquityPct: number;
  revenuePerShareTtm: number;
  epsTtm: number;
  peRatio: number;
  revenueGrowthYoy: number;
}

export interface NewsItem {
  headline: string;
  summary: string;
  source: string;
  url: string;
  datetime: number;
}

export interface WatchlistItem {
  ticker: string;
  companyName: string | null;
  addedAt: string;
}

export interface ThesisResponse {
  ticker: string;
  thesisText: string;
  generatedAt: string;
  cached: boolean;
}

export type TradeSide = 'BUY' | 'SELL';

export interface Position {
  ticker: string;
  companyName: string | null;
  quantity: number;
  avgCost: number;
  currentPrice: number;
  marketValue: number;
  unrealizedPnl: number;
  unrealizedPnlPct: number;
}

export interface Portfolio {
  cash: number;
  startingCash: number;
  positions: Position[];
  positionsValue: number;
  totalValue: number;
  totalPnl: number;
  totalPnlPct: number;
}

export interface Trade {
  id: string;
  ticker: string;
  side: TradeSide;
  quantity: number;
  price: number;
  realizedPnl: number;
  executedAt: string;
}

export interface TradeAnalysis {
  tradeId: string;
  ticker: string;
  analysisText: string;
  generatedAt: string;
  cached: boolean;
}

async function getJson<T>(url: string): Promise<T> {
  const res = await fetch(url);
  if (!res.ok) {
    throw new Error(`Request failed: ${res.status} ${res.statusText}`);
  }
  return res.json();
}

async function postJson<T>(url: string, body?: unknown): Promise<T> {
  const res = await fetch(url, {
    method: 'POST',
    headers: body === undefined ? undefined : { 'Content-Type': 'application/json' },
    body: body === undefined ? undefined : JSON.stringify(body),
  });
  if (!res.ok) {
    const payload = await res.json().catch(() => null);
    throw new Error(payload?.error ?? `Request failed: ${res.status}`);
  }
  return res.json();
}

export const companyApi = {
  search: (query: string) =>
    getJson<SearchResult[]>(`/api/companies/search?q=${encodeURIComponent(query)}`),
  overview: (ticker: string) =>
    getJson<CompanyOverview>(`/api/companies/${ticker}/overview`),
  financials: (ticker: string) =>
    getJson<CompanyFinancials>(`/api/companies/${ticker}/financials`),
  news: (ticker: string) =>
    getJson<NewsItem[]>(`/api/companies/${ticker}/news`),
};

export const watchlistApi = {
  list: () => getJson<WatchlistItem[]>('/api/watchlist'),
  add: async (ticker: string, companyName?: string) => {
    const res = await fetch('/api/watchlist', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ ticker, companyName }),
    });
    if (!res.ok) throw new Error(`Request failed: ${res.status}`);
    return res.json() as Promise<WatchlistItem>;
  },
  remove: async (ticker: string) => {
    const res = await fetch(`/api/watchlist/${ticker}`, { method: 'DELETE' });
    if (!res.ok) throw new Error(`Request failed: ${res.status}`);
  },
};

export const thesisApi = {
  get: (ticker: string, refresh = false) =>
    getJson<ThesisResponse>(`/api/thesis/${ticker}${refresh ? '?refresh=true' : ''}`),
};

export const paperTradingApi = {
  portfolio: () => getJson<Portfolio>('/api/paper/portfolio'),
  trades: () => getJson<Trade[]>('/api/paper/trades'),
  trade: (ticker: string, side: TradeSide, quantity: number) =>
    postJson<Trade>('/api/paper/trades', { ticker, side, quantity }),
  reset: () => postJson<Portfolio>('/api/paper/reset'),
  analysis: (tradeId: string, refresh = false) =>
    getJson<TradeAnalysis>(`/api/paper/trades/${tradeId}/analysis${refresh ? '?refresh=true' : ''}`),
};
