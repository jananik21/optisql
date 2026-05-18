import type { PlanNodeCategory } from '@/types/executionPlan';

export interface PlanNodeStyle {
  category: PlanNodeCategory;
  label: string;
  borderClass: string;
  badgeClass: string;
  iconClass: string;
}

const STYLES: Record<PlanNodeCategory, PlanNodeStyle> = {
  seq_scan: {
    category: 'seq_scan',
    label: 'Sequential Scan',
    borderClass: 'border-l-rose-500',
    badgeClass: 'bg-rose-500/15 text-rose-300 ring-rose-500/30',
    iconClass: 'text-rose-400',
  },
  index_scan: {
    category: 'index_scan',
    label: 'Index Scan',
    borderClass: 'border-l-emerald-500',
    badgeClass: 'bg-emerald-500/15 text-emerald-300 ring-emerald-500/30',
    iconClass: 'text-emerald-400',
  },
  nested_loop: {
    category: 'nested_loop',
    label: 'Nested Loop',
    borderClass: 'border-l-cyan-500',
    badgeClass: 'bg-cyan-500/15 text-cyan-300 ring-cyan-500/30',
    iconClass: 'text-cyan-400',
  },
  hash_join: {
    category: 'hash_join',
    label: 'Hash Join',
    borderClass: 'border-l-brand',
    badgeClass: 'bg-brand-muted text-brand ring-brand/30',
    iconClass: 'text-brand',
  },
  other: {
    category: 'other',
    label: 'Plan Node',
    borderClass: 'border-l-slate-500',
    badgeClass: 'bg-surface-overlay text-slate-300 ring-surface-border',
    iconClass: 'text-slate-400',
  },
};

export function getPlanNodeStyle(category: PlanNodeCategory): PlanNodeStyle {
  return STYLES[category];
}

export function categorizeNodeType(nodeType: string): PlanNodeCategory {
  const normalized = nodeType.toLowerCase();
  if (normalized === 'seq scan') {
    return 'seq_scan';
  }
  if (normalized.includes('index scan') || normalized.includes('bitmap')) {
    return 'index_scan';
  }
  if (normalized.includes('nested loop')) {
    return 'nested_loop';
  }
  if (normalized.includes('hash join')) {
    return 'hash_join';
  }
  return 'other';
}
