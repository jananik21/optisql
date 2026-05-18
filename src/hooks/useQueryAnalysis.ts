import { useCallback, useState } from 'react';
import { analyzeQuery } from '@/services/queryAnalysisService';
import type { QueryAnalysisResponse } from '@/types/queryAnalysis';

export const SESSION_LAST_ANALYSIS_KEY = 'optisql:lastAnalysis';
export const SESSION_LAST_ANALYZED_QUERY_KEY = 'optisql:lastAnalyzedQuery';

interface UseQueryAnalysisResult {
  result: QueryAnalysisResponse | null;
  loading: boolean;
  error: string | null;
  analyze: (query: string) => Promise<void>;
  reset: () => void;
}

function readStoredAnalysis(): QueryAnalysisResponse | null {
  if (typeof sessionStorage === 'undefined') {
    return null;
  }
  try {
    const raw = sessionStorage.getItem(SESSION_LAST_ANALYSIS_KEY);
    if (!raw) {
      return null;
    }
    return JSON.parse(raw) as QueryAnalysisResponse;
  } catch {
    return null;
  }
}

function writeStoredAnalysis(response: QueryAnalysisResponse): void {
  if (typeof sessionStorage === 'undefined') {
    return;
  }
  const withoutRawPlan: QueryAnalysisResponse =
    response.executionInsights != null
      ? {
          ...response,
          executionInsights: {
            ...response.executionInsights,
            rawPlanJson: undefined,
          },
        }
      : response;

  try {
    sessionStorage.setItem(SESSION_LAST_ANALYSIS_KEY, JSON.stringify(response));
  } catch {
    try {
      sessionStorage.setItem(SESSION_LAST_ANALYSIS_KEY, JSON.stringify(withoutRawPlan));
    } catch {
      /* ignore quota */
    }
  }
}

function clearStoredSession(): void {
  if (typeof sessionStorage === 'undefined') {
    return;
  }
  sessionStorage.removeItem(SESSION_LAST_ANALYSIS_KEY);
  sessionStorage.removeItem(SESSION_LAST_ANALYZED_QUERY_KEY);
}

export function useQueryAnalysis(): UseQueryAnalysisResult {
  const [result, setResult] = useState<QueryAnalysisResponse | null>(() => readStoredAnalysis());
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const analyze = useCallback(async (query: string) => {
    const trimmed = query.trim();
    if (!trimmed) {
      setError('Please enter a SQL query to analyze.');
      return;
    }

    setLoading(true);
    setError(null);

    try {
      const response = await analyzeQuery({ query: trimmed });
      setResult(response);
      writeStoredAnalysis(response);
      sessionStorage.setItem(SESSION_LAST_ANALYZED_QUERY_KEY, trimmed);
    } catch (err) {
      setResult(null);
      setError(err instanceof Error ? err.message : 'Failed to analyze query');
    } finally {
      setLoading(false);
    }
  }, []);

  const reset = useCallback(() => {
    setResult(null);
    setError(null);
    clearStoredSession();
  }, []);

  return { result, loading, error, analyze, reset };
}
