export function formatPlanCost(cost: number | undefined): string {
  if (cost == null || Number.isNaN(cost)) {
    return '—';
  }
  if (cost >= 1000) {
    return cost.toLocaleString(undefined, { maximumFractionDigits: 0 });
  }
  return cost.toFixed(2);
}

export function formatPlanRows(rows: number | undefined): string {
  if (rows == null || Number.isNaN(rows)) {
    return '—';
  }
  return rows.toLocaleString();
}

export function formatPlanTimeMs(ms: number | undefined): string {
  if (ms == null || Number.isNaN(ms)) {
    return '—';
  }
  if (ms < 1) {
    return `${(ms * 1000).toFixed(1)} µs`;
  }
  if (ms < 1000) {
    return `${ms.toFixed(2)} ms`;
  }
  return `${(ms / 1000).toFixed(2)} s`;
}
