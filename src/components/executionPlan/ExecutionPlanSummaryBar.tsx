import { Clock, Coins, Rows3 } from 'lucide-react';
import type { ExecutionPlanTree } from '@/types/executionPlan';
import { formatPlanCost, formatPlanRows, formatPlanTimeMs } from '@/utils/executionPlan/formatPlanMetrics';

interface ExecutionPlanSummaryBarProps {
  plan: ExecutionPlanTree;
}

function SummaryStat({
  icon: Icon,
  label,
  value,
}: {
  icon: typeof Clock;
  label: string;
  value: string;
}) {
  return (
    <div className="flex items-center gap-3 rounded-lg border border-surface-border bg-surface-overlay/50 px-4 py-3">
      <Icon className="h-4 w-4 shrink-0 text-accent" />
      <div>
        <p className="text-[10px] font-medium uppercase tracking-wide text-slate-500">{label}</p>
        <p className="font-mono text-sm tabular-nums text-white">{value}</p>
      </div>
    </div>
  );
}

export function ExecutionPlanSummaryBar({ plan }: ExecutionPlanSummaryBarProps) {
  const totalRows = plan.root ? sumActualRows(plan.root) : undefined;

  return (
    <div className="grid gap-3 sm:grid-cols-3">
      <SummaryStat icon={Coins} label="Total cost" value={formatPlanCost(plan.totalCost)} />
      <SummaryStat icon={Rows3} label="Rows scanned" value={formatPlanRows(totalRows)} />
      <SummaryStat icon={Clock} label="Execution time" value={formatPlanTimeMs(plan.executionTimeMs)} />
    </div>
  );
}

function sumActualRows(node: ExecutionPlanTree['root']): number | undefined {
  if (!node) {
    return undefined;
  }

  let total = 0;
  let hasValue = false;

  function walk(n: NonNullable<ExecutionPlanTree['root']>) {
    if (n.category === 'seq_scan' || n.category === 'index_scan') {
      const rows = n.actualRows ?? n.planRows;
      if (rows != null) {
        total += rows;
        hasValue = true;
      }
    }
    n.children.forEach(walk);
  }

  walk(node);
  return hasValue ? total : undefined;
}
