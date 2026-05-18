import type { IssueSeverity } from '@/types/queryAnalysis';

export function getSeverityStyles(severity: IssueSeverity): {
  border: string;
  badge: string;
  icon: string;
} {
  switch (severity) {
    case 'ERROR':
      return {
        border: 'border-rose-500/40',
        badge: 'bg-rose-500/15 text-rose-400',
        icon: 'text-rose-400',
      };
    case 'WARNING':
      return {
        border: 'border-amber-500/40',
        badge: 'bg-amber-500/15 text-amber-400',
        icon: 'text-amber-400',
      };
    default:
      return {
        border: 'border-sky-500/40',
        badge: 'bg-sky-500/15 text-sky-400',
        icon: 'text-sky-400',
      };
  }
}
