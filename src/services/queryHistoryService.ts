import { apiClient } from '@/api/client';
import type { QueryHistoryEntry } from '@/types/queryAnalysis';

const HISTORY_PATH = '/api/v1/query/history';

export async function fetchQueryHistory(): Promise<QueryHistoryEntry[]> {
  const { data } = await apiClient.get<QueryHistoryEntry[]>(HISTORY_PATH);
  return data;
}
