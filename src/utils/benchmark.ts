export function formatMilliseconds(ms: number | null | undefined): string {
  if (ms == null || Number.isNaN(ms)) {
    return '—';
  }
  if (ms < 1) {
    return `${(ms * 1000).toFixed(0)} µs`;
  }
  if (ms < 1000) {
    return `${ms.toFixed(2)} ms`;
  }
  return `${(ms / 1000).toFixed(2)} s`;
}

export function formatPercent(value: number | null | undefined): string {
  if (value == null || Number.isNaN(value)) {
    return '—';
  }
  const sign = value > 0 ? '+' : '';
  return `${sign}${value.toFixed(1)}%`;
}

export function improvementColor(percent: number | null | undefined): string {
  if (percent == null || Number.isNaN(percent)) {
    return 'text-slate-400';
  }
  if (percent >= 20) {
    return 'text-emerald-400';
  }
  if (percent >= 0) {
    return 'text-amber-400';
  }
  return 'text-rose-400';
}
