import { Clock, Search } from 'lucide-react';
import { useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { LoadingSpinner } from '@/components/ui/LoadingSpinner';
import { PageContainer } from '@/layouts/PageContainer';
import { fetchQueryHistory } from '@/services/queryHistoryService';
import type { QueryHistoryEntry } from '@/types/queryAnalysis';
import { getScoreColor } from '@/utils/score';

function formatDate(iso: string): string {
  return new Intl.DateTimeFormat(undefined, {
    dateStyle: 'medium',
    timeStyle: 'short',
  }).format(new Date(iso));
}

function truncateQuery(sql: string, maxLength = 500): string {
  const normalized = sql.replace(/\s+/g, ' ').trim();
  if (normalized.length <= maxLength) {
    return normalized;
  }
  return `${normalized.slice(0, maxLength)}…`;
}

export function HistoryPage() {
  const location = useLocation();
  const [entries, setEntries] = useState<QueryHistoryEntry[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;

    async function load() {
      setLoading(true);
      setError(null);
      try {
        const data = await fetchQueryHistory();
        if (!cancelled) {
          setEntries(data);
        }
      } catch (err) {
        if (!cancelled) {
          setError(err instanceof Error ? err.message : 'Failed to load history');
        }
      } finally {
        if (!cancelled) {
          setLoading(false);
        }
      }
    }

    void load();
    return () => {
      cancelled = true;
    };
  }, [location.pathname, location.key]);

  return (
    <PageContainer
      title="Analysis History"
      description="Review past query analyses saved by the engine."
    >
      {loading && (
        <div className="flex justify-center py-16">
          <LoadingSpinner size="lg" label="Loading history…" />
        </div>
      )}

      {error && (
        <div className="rounded-lg border border-rose-500/40 bg-rose-500/10 p-4 text-sm text-rose-300">
          {error}
        </div>
      )}

      {!loading && !error && entries.length === 0 && (
        <div className="card flex flex-col items-center justify-center px-6 py-20 text-center">
          <div className="flex h-14 w-14 items-center justify-center rounded-full bg-surface-overlay">
            <Clock className="h-7 w-7 text-slate-500" />
          </div>
          <h2 className="mt-4 text-lg font-semibold text-white">No history yet</h2>
          <p className="mt-2 max-w-md text-sm text-slate-500">
            Run a query analysis on the dashboard and it will appear here.
          </p>
          <Link to="/dashboard" className="btn-secondary mt-6">
            <Search className="h-4 w-4" />
            Analyze a query
          </Link>
        </div>
      )}

      {!loading && !error && entries.length > 0 && (
        <div className="space-y-4">
          {entries.map((entry) => (
            <article key={entry.id} className="card p-5">
              <div className="flex flex-wrap items-center justify-between gap-3">
                <time className="text-sm text-slate-500" dateTime={entry.createdAt}>
                  {formatDate(entry.createdAt)}
                </time>
                {entry.score != null && (
                  <span
                    className={`rounded-full bg-surface-overlay px-3 py-1 text-sm font-semibold tabular-nums ${getScoreColor(entry.score)}`}
                  >
                    Score {entry.score}
                  </span>
                )}
              </div>
              <div className="mt-4 grid gap-4 lg:grid-cols-2">
                <div>
                  <h3 className="text-xs font-medium uppercase tracking-wide text-slate-500">
                    Original
                  </h3>
                  <pre className="mt-2 overflow-x-auto rounded-lg bg-surface-overlay p-3 text-sm text-slate-300">
                    {truncateQuery(entry.originalQuery)}
                  </pre>
                </div>
                <div>
                  <h3 className="text-xs font-medium uppercase tracking-wide text-slate-500">
                    Optimized
                  </h3>
                  <pre className="mt-2 overflow-x-auto rounded-lg bg-surface-overlay p-3 text-sm text-emerald-300/90">
                    {truncateQuery(entry.optimizedQuery ?? '')}
                  </pre>
                </div>
              </div>
            </article>
          ))}
        </div>
      )}
    </PageContainer>
  );
}
