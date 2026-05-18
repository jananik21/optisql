import type { ExecutionPlanNode } from '@/types/executionPlan';
import { ExecutionPlanNodeView } from './ExecutionPlanNodeView';

interface ExecutionPlanTreeViewProps {
  root: ExecutionPlanNode;
}

export function ExecutionPlanTreeView({ root }: ExecutionPlanTreeViewProps) {
  return (
    <div className="execution-plan-tree execution-plan-viz__scroll space-y-2 pr-1">
      <ExecutionPlanNodeView node={root} defaultExpanded />
    </div>
  );
}
