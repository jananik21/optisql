import { ChevronDown, ChevronRight } from 'lucide-react';
import { useState } from 'react';
import type { ExecutionPlanNode } from '@/types/executionPlan';
import { getPlanNodeStyle } from '@/utils/executionPlan/planNodeStyles';
import { PlanNodeBadge } from './PlanNodeBadge';
import { PlanNodeMetrics } from './PlanNodeMetrics';

interface ExecutionPlanNodeViewProps {
  node: ExecutionPlanNode;
  depth?: number;
  defaultExpanded?: boolean;
}

export function ExecutionPlanNodeView({
  node,
  depth = 0,
  defaultExpanded = depth < 2,
}: ExecutionPlanNodeViewProps) {
  const [expanded, setExpanded] = useState(defaultExpanded);
  const hasChildren = node.children.length > 0;
  const style = getPlanNodeStyle(node.category);

  return (
    <div className={`execution-plan-node border-l-4 ${style.borderClass}`}>
      <button
        type="button"
        className="execution-plan-node__header"
        onClick={() => hasChildren && setExpanded((prev) => !prev)}
        aria-expanded={hasChildren ? expanded : undefined}
      >
        <span
          className={`execution-plan-node__toggle ${hasChildren ? '' : 'execution-plan-node__toggle--hidden'}`}
        >
          {expanded ? (
            <ChevronDown className="h-4 w-4" />
          ) : (
            <ChevronRight className="h-4 w-4" />
          )}
        </span>

        <div className="execution-plan-node__body">
          <div className="flex flex-wrap items-center gap-2">
            <PlanNodeBadge category={node.category} nodeType={node.nodeType} />
            {node.parentRelationship && (
              <span className="text-xs text-slate-500">({node.parentRelationship})</span>
            )}
          </div>
          <p className="mt-1 text-sm font-medium text-slate-200">{node.label}</p>
          <PlanNodeMetrics node={node} />
        </div>
      </button>

      {hasChildren && expanded && (
        <div className="execution-plan-node__children space-y-2 pb-2 pt-1">
          {node.children.map((child) => (
            <ExecutionPlanNodeView key={child.id} node={child} depth={depth + 1} />
          ))}
        </div>
      )}
    </div>
  );
}

