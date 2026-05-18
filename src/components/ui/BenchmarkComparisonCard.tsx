import { Gauge, Timer, Coins, ScanLine } from 'lucide-react';
import type { BenchmarkResult } from '@/types/queryAnalysis';
import { formatMilliseconds, formatPercent, improvementColor } from '@/utils/benchmark';

interface BenchmarkComparisonCardProps {
  benchmark: BenchmarkResult;
}

function MetricTile({
  label,
  original,
  optimized,
}: {
  label: string;
  original: string;
  optimized: string;
}) {
  return (
    <div className="rounded-lg border border-surface-border bg-surface-overlay/50 p-4">
      <p className="text-xs font-medium uppercase tracking-wide text-slate-500">{label}</p>
      <div className="mt-3 grid grid-cols-2 gap-3 text-sm">
        <div>
          <p className="text-xs text-slate-500">Original</p>
          <p className="mt-0.5 font-mono tabular-nums text-slate-300">{original}</p>
        </div>
        <div>
          <p className="text-xs text-slate-500">Optimized</p>
          <p className="mt-0.5 font-mono tabular-nums text-emerald-300">{optimized}</p>
        </div>
      </div>
    </div>
  );
}

export function BenchmarkComparisonCard({ benchmark }: BenchmarkComparisonCardProps) {
  const original = benchmark.original;
  const optimized = benchmark.optimized;

  if (!benchmark.available) {
    const missingRelation =
      benchmark.summary?.includes('not present in the configured explain PostgreSQL database') ?? false;
    return (
      <div className="space-y-3 rounded-lg border border-dashed border-surface-border bg-surface-overlay/50 p-6 text-center text-sm text-slate-500">
        <p>{benchmark.summary ?? 'Benchmark unavailable. Enable PostgreSQL EXPLAIN to compare query performance.'}</p>
        {missingRelation && (
          <p className="text-xs text-slate-600">
            Create the referenced tables in your explain database, or point the JDBC URL at the database
            that already has them. Rule-based optimization still runs without a benchmark.
          </p>
        )}
      </div>
    );
  }

  return (
    <div className="space-y-4">
      {benchmark.summary && <p className="text-sm text-slate-400">{benchmark.summary}</p>}

      <div className="grid gap-4 sm:grid-cols-2">
        <div className="rounded-lg border border-brand/30 bg-brand-muted/30 p-4">
          <div className="flex items-center gap-2 text-brand">
            <Gauge className="h-4 w-4" />
            <span className="text-xs font-medium uppercase tracking-wide">Performance gain</span>
          </div>
          <p
            className={`mt-2 text-3xl font-bold tabular-nums ${improvementColor(benchmark.performanceImprovementPercent)}`}
          >
            {formatPercent(benchmark.performanceImprovementPercent)}
          </p>
        </div>
        <div className="rounded-lg border border-accent/30 bg-accent/10 p-4">
          <div className="flex items-center gap-2 text-accent">
            <Coins className="h-4 w-4" />
            <span className="text-xs font-medium uppercase tracking-wide">Cost reduction</span>
          </div>
          <p
            className={`mt-2 text-3xl font-bold tabular-nums ${improvementColor(benchmark.costReductionPercent)}`}
          >
            {formatPercent(benchmark.costReductionPercent)}
          </p>
        </div>
      </div>

      <div className="grid gap-4 md:grid-cols-2">
        <MetricTile
          label="Execution time"
          original={formatMilliseconds(original?.executionTimeMs)}
          optimized={formatMilliseconds(optimized?.executionTimeMs)}
        />
        <MetricTile
          label="Planner cost"
          original={original?.totalCost?.toFixed(2) ?? '—'}
          optimized={optimized?.totalCost?.toFixed(2) ?? '—'}
        />
        <MetricTile
          label="Rows scanned"
          original={original?.rowsScanned?.toLocaleString() ?? '—'}
          optimized={optimized?.rowsScanned?.toLocaleString() ?? '—'}
        />
        <div className="rounded-lg border border-surface-border bg-surface-overlay/50 p-4">
          <div className="flex items-center gap-2 text-slate-500">
            <ScanLine className="h-4 w-4" />
            <p className="text-xs font-medium uppercase tracking-wide">Scan types</p>
          </div>
          <div className="mt-3 space-y-3 text-sm">
            <div>
              <p className="text-xs text-slate-500">Original</p>
              <p className="mt-1 text-slate-300">
                {original?.scanTypes?.length ? original.scanTypes.join(', ') : '—'}
              </p>
            </div>
            <div>
              <p className="text-xs text-slate-500">Optimized</p>
              <p className="mt-1 text-emerald-300">
                {optimized?.scanTypes?.length ? optimized.scanTypes.join(', ') : '—'}
              </p>
            </div>
          </div>
        </div>
      </div>

      {(original?.planningTimeMs != null || optimized?.planningTimeMs != null) && (
        <div className="flex items-center gap-2 text-xs text-slate-500">
          <Timer className="h-3.5 w-3.5" />
          <span>
            Planning time: {formatMilliseconds(original?.planningTimeMs)} →{' '}
            {formatMilliseconds(optimized?.planningTimeMs)}
          </span>
        </div>
      )}
    </div>
  );
}
