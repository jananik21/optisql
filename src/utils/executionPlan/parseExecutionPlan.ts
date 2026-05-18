import type { ExecutionInsights } from '@/types/queryAnalysis';
import type { ExecutionPlanNode, ExecutionPlanTree } from '@/types/executionPlan';
import { categorizeNodeType } from './planNodeStyles';

interface RawPlanNode {
  'Node Type'?: string;
  'Parent Relationship'?: string;
  'Relation Name'?: string;
  'Index Name'?: string;
  'Startup Cost'?: number;
  'Total Cost'?: number;
  'Plan Rows'?: number;
  'Actual Rows'?: number;
  'Actual Total Time'?: number;
  Plans?: RawPlanNode[];
  [key: string]: unknown;
}

interface RawPlanRoot {
  Plan?: RawPlanNode;
  'Planning Time'?: number;
  'Execution Time'?: number;
  'Total Cost'?: number;
  [key: string]: unknown;
}

let nodeIdCounter = 0;

function nextId(): string {
  nodeIdCounter += 1;
  return `plan-node-${nodeIdCounter}`;
}

function readNumber(value: unknown): number | undefined {
  if (typeof value === 'number' && !Number.isNaN(value)) {
    return value;
  }
  if (typeof value === 'string') {
    const parsed = Number.parseFloat(value.replace(/[^0-9.\-]/g, ''));
    return Number.isNaN(parsed) ? undefined : parsed;
  }
  return undefined;
}

function buildLabel(nodeType: string, relationName?: string, indexName?: string): string {
  if (relationName) {
    return `${nodeType} · ${relationName}`;
  }
  if (indexName) {
    return `${nodeType} · ${indexName}`;
  }
  return nodeType;
}

function parseNode(raw: RawPlanNode, depth: number): ExecutionPlanNode {
  const nodeType = raw['Node Type'] ?? 'Unknown';
  const category = categorizeNodeType(nodeType);
  const relationName = raw['Relation Name'] as string | undefined;
  const indexName = raw['Index Name'] as string | undefined;

  const children: ExecutionPlanNode[] = [];
  const childPlans = raw.Plans;
  if (Array.isArray(childPlans)) {
    for (const child of childPlans) {
      children.push(parseNode(child, depth + 1));
    }
  }

  return {
    id: nextId(),
    nodeType,
    category,
    label: buildLabel(nodeType, relationName, indexName),
    relationName,
    indexName,
    totalCost: readNumber(raw['Total Cost']),
    startupCost: readNumber(raw['Startup Cost']),
    planRows: readNumber(raw['Plan Rows']),
    actualRows: readNumber(raw['Actual Rows']),
    actualTimeMs: readNumber(raw['Actual Total Time']),
    parentRelationship: raw['Parent Relationship'],
    children,
  };
}

function parseRawRoot(raw: unknown): ExecutionPlanTree {
  nodeIdCounter = 0;

  if (!raw || typeof raw !== 'object') {
    return { available: false, errorMessage: 'Invalid execution plan payload' };
  }

  const envelope = raw as RawPlanRoot | RawPlanRoot[];
  const planRoot = Array.isArray(envelope) ? envelope[0] : envelope;

  if (!planRoot) {
    return { available: false, errorMessage: 'Execution plan array is empty' };
  }

  const planNode = planRoot.Plan ?? (planRoot as unknown as RawPlanNode);
  if (!planNode || !planNode['Node Type']) {
    return { available: false, errorMessage: 'Execution plan root node is missing' };
  }

  const root = parseNode(planNode, 0);

  return {
    available: true,
    planningTimeMs: readNumber(planRoot['Planning Time']),
    executionTimeMs: readNumber(planRoot['Execution Time']),
    totalCost: readNumber(planRoot['Total Cost']) ?? root.totalCost,
    root,
  };
}

export function parseExecutionPlanFromInsights(insights: ExecutionInsights | null | undefined): ExecutionPlanTree {
  if (!insights) {
    return { available: false, errorMessage: 'No execution insights returned' };
  }

  if (!insights.planAvailable) {
    return {
      available: false,
      summaryLines: insights.summaryLines,
      errorMessage:
        insights.unavailableReason ?? insights.summaryLines?.[0] ?? 'Execution plan not available',
    };
  }

  if (!insights.rawPlanJson?.trim()) {
    return {
      available: false,
      summaryLines: insights.summaryLines,
      planningTimeMs: insights.planningTimeMs,
      executionTimeMs: insights.executionTimeMs,
      totalCost: insights.totalCost,
      errorMessage: 'Raw plan JSON missing from response',
    };
  }

  try {
    const raw = JSON.parse(insights.rawPlanJson) as unknown;
    const tree = parseRawRoot(raw);

    return {
      ...tree,
      planningTimeMs: tree.planningTimeMs ?? insights.planningTimeMs,
      executionTimeMs: tree.executionTimeMs ?? insights.executionTimeMs,
      totalCost: tree.totalCost ?? insights.totalCost,
      summaryLines: insights.summaryLines,
    };
  } catch {
    return {
      available: false,
      summaryLines: insights.summaryLines,
      errorMessage: 'Failed to parse execution plan JSON',
    };
  }
}
