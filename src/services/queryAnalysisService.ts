import { apiClient } from '@/api/client';
import type { QueryAnalysisRequest, QueryAnalysisResponse } from '@/types/queryAnalysis';

const ANALYZE_PATH = '/api/v1/query/analyze';

export async function analyzeQuery(
  request: QueryAnalysisRequest
): Promise<QueryAnalysisResponse> {
  const { data } = await apiClient.post<QueryAnalysisResponse>(ANALYZE_PATH, request);
  return data;
}
