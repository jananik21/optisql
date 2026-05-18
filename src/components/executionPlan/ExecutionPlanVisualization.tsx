import { useMemo } from 'react';
import { GitBranch } from 'lucide-react';
import type { ExecutionInsights, PlanUnavailableCode } from '@/types/queryAnalysis';
import { parseExecutionPlanFromInsights } from '@/utils/executionPlan/parseExecutionPlan';
import { ExecutionPlanSummaryBar } from './ExecutionPlanSummaryBar';
import { ExecutionPlanTreeView } from './ExecutionPlanTreeView';
import './executionPlan.css';

export interface ExecutionPlanVisualizationProps {
  insights: ExecutionInsights | null | undefined;
  className?: string;
}

export function ExecutionPlanVisualization({ insights, className = '' }: ExecutionPlanVisualizationProps) {
  const plan = useMemo(() => parseExecutionPlanFromInsights(insights), [insights]);

  if (!plan.available || !plan.root) {
    return (
      <div
        className={`rounded-lg border border-dashed border-surface-border bg-surface-overlay/50 p-8 text-center text-sm text-slate-500 ${className}`}
      >
        <GitBranch className="mx-auto mb-3 h-8 w-8 text-slate-600" />
        <p className="text-slate-400">
          {insights?.unavailableReason ?? plan.errorMessage ?? 'Execution plan not available'}
        </p>
        <p className="mt-3 text-xs text-slate-500">
          Rule-based issues, optimized SQL, and AI suggestions still work without a live plan. Plans and
          benchmarks require the same tables in your explain PostgreSQL database.
        </p>
        <UnavailableGuidance code={insights?.unavailableCode} />
      </div>
    );
  }

  return (
    <div className={`space-y-4 ${className}`}>
      <ExecutionPlanSummaryBar plan={plan} />
      {plan.planningTimeMs != null && (
        <p className="text-xs text-slate-500">
          Planning time: {plan.planningTimeMs.toFixed(2)} ms
        </p>
      )}
      <ExecutionPlanTreeView root={plan.root} />
    </div>
  );
}

function UnavailableGuidance({ code }: { code?: PlanUnavailableCode | null }) {
  if (code === 'MISSING_RELATION') {
    return (
      <div className="mt-4 rounded-lg border border-amber-500/30 bg-amber-500/10 p-4 text-left text-xs text-amber-200/90">
        <p className="font-medium text-amber-200">Tables missing in explain database</p>
        <p className="mt-2 text-amber-200/80">
          Point <code className="text-accent">optisql.explain.postgresql.jdbc-url</code> at a PostgreSQL
          instance that contains the schemas and tables your query references, or create matching tables
          there. Optisql cannot run EXPLAIN against objects that do not exist.
        </p>
      </div>
    );
  }

  if (code !== 'EXPLAIN_DISABLED' && code != null) {
    return null;
  }

  return (
    <div className="mt-4 rounded-lg border border-surface-border bg-surface-overlay/40 p-4 text-left text-xs text-slate-500">
      <p className="font-medium text-slate-400">Enable EXPLAIN on the engine</p>
      <ol className="mt-2 list-decimal space-y-1.5 pl-4">
        <li>
          Start PostgreSQL:{' '}
          <code className="text-accent">cd optisql-engine && docker compose up -d</code>
        </li>
        <li>
          Run with dev profile:{' '}
          <code className="text-accent">
            ./gradlew bootRun --args=&apos;--spring.profiles.active=dev&apos;
          </code>
        </li>
        <li>
          Or set <code className="text-accent">OPTISQL_EXPLAIN_POSTGRESQL_ENABLED=true</code> and JDBC URL
          env vars, then restart.
        </li>
      </ol>
    </div>
  );
}
