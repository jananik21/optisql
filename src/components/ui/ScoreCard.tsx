import { Gauge } from 'lucide-react';
import { getScoreColor, getScoreLabel } from '@/utils/score';

interface ScoreCardProps {
  score: number;
}

export function ScoreCard({ score }: ScoreCardProps) {
  const color = getScoreColor(score);
  const label = getScoreLabel(score);

  return (
    <div className="card p-6">
      <div className="flex items-center gap-2 text-slate-400">
        <Gauge className="h-5 w-5" />
        <span className="text-sm font-medium uppercase tracking-wide">Optimization Score</span>
      </div>
      <p className={`mt-3 text-5xl font-bold tabular-nums ${color}`}>{score}</p>
      <p className="mt-1 text-sm text-slate-500">{label}</p>
      <div className="mt-4 h-2 overflow-hidden rounded-full bg-surface-overlay">
        <div
          className={`h-full rounded-full transition-all duration-500 ${
            score >= 80 ? 'bg-emerald-500' : score >= 60 ? 'bg-amber-500' : 'bg-rose-500'
          }`}
          style={{ width: `${Math.min(100, Math.max(0, score))}%` }}
        />
      </div>
    </div>
  );
}
