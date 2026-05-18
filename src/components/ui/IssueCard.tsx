import { AlertCircle, AlertTriangle, Info } from 'lucide-react';
import type { QueryIssue } from '@/types/queryAnalysis';
import { getSeverityStyles } from '@/utils/severity';

interface IssueCardProps {
  issue: QueryIssue;
}

function SeverityIcon({ severity }: { severity: QueryIssue['severity'] }) {
  const { icon } = getSeverityStyles(severity);
  const className = `h-4 w-4 shrink-0 ${icon}`;
  switch (severity) {
    case 'ERROR':
      return <AlertCircle className={className} />;
    case 'WARNING':
      return <AlertTriangle className={className} />;
    default:
      return <Info className={className} />;
  }
}

export function IssueCard({ issue }: IssueCardProps) {
  const { border, badge } = getSeverityStyles(issue.severity);

  return (
    <div className={`rounded-lg border bg-surface-overlay/50 p-4 ${border}`}>
      <div className="flex items-start gap-3">
        <SeverityIcon severity={issue.severity} />
        <div className="min-w-0 flex-1">
          <span className={`inline-block rounded px-2 py-0.5 text-xs font-semibold uppercase ${badge}`}>
            {issue.severity}
          </span>
          <p className="mt-2 text-sm leading-relaxed text-slate-300">{issue.message}</p>
        </div>
      </div>
    </div>
  );
}
