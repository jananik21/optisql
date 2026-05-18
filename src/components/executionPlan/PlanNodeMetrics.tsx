import type { ExecutionPlanNode } from '@/types/executionPlan';
import { formatPlanCost, formatPlanRows, formatPlanTimeMs } from '@/utils/executionPlan/formatPlanMetrics';

interface PlanNodeMetricsProps {
  node: ExecutionPlanNode;
}

function MetricPill({ label, value }: { label: string; value: string }) {
  return (
    <div className="rounded-md bg-surface-overlay/80 px-2.5 py-1.5">
      <p className="text-[10px] font-medium uppercase tracking-wide text-slate-500">{label}</p>
      <p className="mt-0.5 font-mono text-sm tabular-nums text-slate-200">{value}</p>
    </div>
  );
}

export function PlanNodeMetrics({ node }: PlanNodeMetricsProps) {
  return (
    <div className="execution-plan-node__metrics">
      <MetricPill label="Cost" value={formatPlanCost(node.totalCost)} />
      <MetricPill label="Rows" value={formatPlanRows(node.actualRows ?? node.planRows)} />
      <MetricPill label="Time" value={formatPlanTimeMs(node.actualTimeMs)} />
    </div>
  );
}
