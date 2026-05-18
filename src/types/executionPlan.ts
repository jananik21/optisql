export type PlanNodeCategory = 'seq_scan' | 'index_scan' | 'nested_loop' | 'hash_join' | 'other';

export interface ExecutionPlanNode {
  id: string;
  nodeType: string;
  category: PlanNodeCategory;
  label: string;
  relationName?: string;
  indexName?: string;
  totalCost?: number;
  startupCost?: number;
  planRows?: number;
  actualRows?: number;
  actualTimeMs?: number;
  parentRelationship?: string;
  children: ExecutionPlanNode[];
}

export interface ExecutionPlanTree {
  available: boolean;
  planningTimeMs?: number;
  executionTimeMs?: number;
  totalCost?: number;
  root?: ExecutionPlanNode;
  summaryLines?: string[];
  errorMessage?: string;
}
