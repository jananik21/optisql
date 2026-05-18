import { Box, GitBranch, Merge, Search, Table2 } from 'lucide-react';
import type { PlanNodeCategory } from '@/types/executionPlan';
import { getPlanNodeStyle } from '@/utils/executionPlan/planNodeStyles';

interface PlanNodeBadgeProps {
  category: PlanNodeCategory;
  nodeType: string;
}

function PlanNodeIcon({ category }: { category: PlanNodeCategory }) {
  const className = `h-3.5 w-3.5 ${getPlanNodeStyle(category).iconClass}`;
  switch (category) {
    case 'seq_scan':
      return <Table2 className={className} />;
    case 'index_scan':
      return <Search className={className} />;
    case 'nested_loop':
      return <GitBranch className={className} />;
    case 'hash_join':
      return <Merge className={className} />;
    default:
      return <Box className={className} />;
  }
}

export function PlanNodeBadge({ category, nodeType }: PlanNodeBadgeProps) {
  const style = getPlanNodeStyle(category);

  return (
    <span
      className={`inline-flex items-center gap-1.5 rounded-md px-2 py-0.5 text-xs font-medium ring-1 ring-inset ${style.badgeClass}`}
    >
      <PlanNodeIcon category={category} />
      {nodeType}
    </span>
  );
}
