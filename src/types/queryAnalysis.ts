export type IssueSeverity = 'INFO' | 'WARNING' | 'ERROR';

export interface QueryAnalysisRequest {
  query: string;
}

export interface QueryIssue {
  severity: IssueSeverity;
  message: string;
}

export type ValidationStatus =
  | 'AI_OPTIMIZED'
  | 'RULE_BASED_FALLBACK'
  | 'AI_FAILED_FALLBACK'
  | 'SKIPPED';

export type PlanUnavailableCode =
  | 'EXPLAIN_DISABLED'
  | 'MISSING_RELATION'
  | 'TIMEOUT'
  | 'ERROR';

export interface ExecutionInsights {
  planAvailable: boolean;
  totalCost?: number;
  planningTimeMs?: number;
  executionTimeMs?: number;
  sequentialScans?: string[];
  indexScans?: string[];
  joinTypes?: string[];
  summaryLines?: string[];
  rawPlanJson?: string;
  unavailableCode?: PlanUnavailableCode | null;
  unavailableReason?: string | null;
}

export interface QueryPerformanceMetrics {
  planCaptured: boolean;
  timedOut?: boolean;
  errorMessage?: string | null;
  executionTimeMs?: number | null;
  totalCost?: number | null;
  rowsScanned?: number | null;
  scanTypes?: string[];
  planningTimeMs?: number | null;
}

export interface BenchmarkResult {
  available: boolean;
  summary?: string | null;
  original?: QueryPerformanceMetrics | null;
  optimized?: QueryPerformanceMetrics | null;
  performanceImprovementPercent?: number | null;
  costReductionPercent?: number | null;
}

export interface QueryAnalysisResponse {
  originalQuery: string;
  issues: QueryIssue[];
  optimizedQuery: string;
  score: number;
  aiOptimizedQuery?: string | null;
  optimizationExplanation?: string | null;
  recommendedIndexes?: string[];
  executionInsights?: ExecutionInsights | null;
  validationStatus?: ValidationStatus;
  benchmarkResult?: BenchmarkResult | null;
}

export interface QueryHistoryEntry {
  id: string;
  originalQuery: string;
  optimizedQuery: string;
  score: number | null;
  createdAt: string;
}

export interface ApiErrorResponse {
  timestamp?: string;
  status?: number;
  code?: string;
  error?: string;
  message?: string;
  path?: string;
  details?: string[];
}
