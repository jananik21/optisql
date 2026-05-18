import { AlertCircle, Play, Activity } from 'lucide-react';
import { useState } from 'react';
import { ExecutionPlanVisualization } from '@/components/executionPlan';
import { BenchmarkComparisonCard } from '@/components/ui/BenchmarkComparisonCard';
import { IssueCard } from '@/components/ui/IssueCard';
import { LoadingSpinner } from '@/components/ui/LoadingSpinner';
import { OptimizedQueryCard } from '@/components/ui/OptimizedQueryCard';
import { QueryEditor } from '@/components/ui/QueryEditor';
import { ScoreCard } from '@/components/ui/ScoreCard';
import { SESSION_LAST_ANALYZED_QUERY_KEY, useQueryAnalysis } from '@/hooks/useQueryAnalysis';
import { PageContainer } from '@/layouts/PageContainer';

const DEFAULT_QUERY = `SELECT *
FROM users u
JOIN orders o ON o.user_id = u.id
WHERE u.active = true`;

function readInitialSql(): string {
  if (typeof sessionStorage === 'undefined') {
    return DEFAULT_QUERY;
  }
  try {
    const saved = sessionStorage.getItem(SESSION_LAST_ANALYZED_QUERY_KEY);
    return saved != null && saved.trim() !== '' ? saved : DEFAULT_QUERY;
  } catch {
    return DEFAULT_QUERY;
  }
}

export function DashboardPage() {
  const [sql, setSql] = useState(readInitialSql);
  const { result, loading, error, analyze } = useQueryAnalysis();

  const handleAnalyze = async () => {
    await analyze(sql);
  };

  return (
    <PageContainer
      title="Query Analyzer"
      description="Paste a SELECT query, run analysis, and review optimization results."
    >
      <div className="grid gap-6 lg:grid-cols-3">
        <div className="space-y-4 lg:col-span-2">
          <QueryEditor value={sql} onChange={setSql} disabled={loading} />
          <button
            type="button"
            onClick={handleAnalyze}
            disabled={loading}
            className="btn-primary w-full sm:w-auto"
          >
            {loading ? (
              'Analyzing…'
            ) : (
              <>
                <Play className="h-4 w-4" />
                Analyze Query
              </>
            )}
          </button>

          {error && (
            <div className="flex items-start gap-3 rounded-lg border border-rose-500/40 bg-rose-500/10 p-4 text-sm text-rose-300">
              <AlertCircle className="mt-0.5 h-4 w-4 shrink-0" />
              <p>{error}</p>
            </div>
          )}
        </div>

        <div className="lg:col-span-1">
          {result ? (
            <ScoreCard score={result.score} />
          ) : (
            <div className="card flex h-full min-h-[180px] items-center justify-center p-6 text-center text-sm text-slate-500">
              Run analysis to see your optimization score
            </div>
          )}
        </div>
      </div>

      {loading && !result && (
        <div className="mt-8 flex justify-center py-12">
          <LoadingSpinner size="lg" label="Analyzing query…" />
        </div>
      )}

      {result && (
        <div className="mt-8 grid gap-6 lg:grid-cols-2">
          <div>
            <h2 className="mb-4 text-lg font-semibold text-white">
              Query Issues
              <span className="ml-2 text-sm font-normal text-slate-500">
                ({result.issues.length})
              </span>
            </h2>
            {result.issues.length === 0 ? (
              <div className="card p-6 text-center text-sm text-slate-500">
                No issues detected. Great job!
              </div>
            ) : (
              <div className="space-y-3">
                {result.issues.map((issue, index) => (
                  <IssueCard key={`${issue.severity}-${index}`} issue={issue} />
                ))}
              </div>
            )}
          </div>
          <div>
            <h2 className="mb-4 text-lg font-semibold text-white">Optimized Query</h2>
            <OptimizedQueryCard query={result.optimizedQuery} />
          </div>
        </div>
      )}

      {result && (
        <section className="mt-10">
          <div className="card p-6">
            <div className="flex items-center gap-2 text-slate-300">
              <Activity className="h-5 w-5 text-accent" />
              <h2 className="text-lg font-semibold">Execution Plan</h2>
            </div>
            <p className="mt-2 text-sm text-slate-500">
              Interactive visualization of PostgreSQL EXPLAIN ANALYZE output from the original query.
            </p>
            <div className="mt-6">
              <ExecutionPlanVisualization insights={result.executionInsights} />
            </div>
          </div>
        </section>
      )}

      {result && (
        <section className="mt-10">
          <div className="card p-6">
            <div className="flex items-center gap-2 text-slate-300">
              <Activity className="h-5 w-5 text-accent" />
              <h2 className="text-lg font-semibold">Performance Benchmark</h2>
            </div>
            <p className="mt-2 text-sm text-slate-500">
              Compares original vs optimized queries using PostgreSQL{' '}
              <code className="rounded bg-surface-overlay px-1.5 py-0.5 text-accent">
                EXPLAIN (ANALYZE, FORMAT JSON)
              </code>
              . Enable{' '}
              <code className="rounded bg-surface-overlay px-1.5 py-0.5 text-accent">
                optisql.explain.postgresql.enabled
              </code>{' '}
              to run live benchmarks.
            </p>
            <div className="mt-6">
              {result.benchmarkResult ? (
                <BenchmarkComparisonCard benchmark={result.benchmarkResult} />
              ) : (
                <div className="rounded-lg border border-dashed border-surface-border bg-surface-overlay/50 p-8 text-center text-sm text-slate-600">
                  Benchmark data not returned by the engine.
                </div>
              )}
            </div>
          </div>
        </section>
      )}
    </PageContainer>
  );
}
