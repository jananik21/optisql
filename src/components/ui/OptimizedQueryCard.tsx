import { CheckCircle2, Copy } from 'lucide-react';
import { useState } from 'react';

interface OptimizedQueryCardProps {
  query: string;
}

export function OptimizedQueryCard({ query }: OptimizedQueryCardProps) {
  const [copied, setCopied] = useState(false);

  const handleCopy = async () => {
    if (!query) return;
    await navigator.clipboard.writeText(query);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  return (
    <div className="card overflow-hidden">
      <div className="flex items-center justify-between border-b border-surface-border bg-surface-overlay px-4 py-2.5">
        <div className="flex items-center gap-2">
          <CheckCircle2 className="h-4 w-4 text-emerald-400" />
          <span className="text-sm font-medium text-slate-300">Optimized Query</span>
        </div>
        <button
          type="button"
          onClick={handleCopy}
          disabled={!query}
          className="flex items-center gap-1.5 rounded-md px-2 py-1 text-xs text-slate-400 transition hover:bg-surface-raised hover:text-slate-200 disabled:opacity-40"
        >
          <Copy className="h-3.5 w-3.5" />
          {copied ? 'Copied' : 'Copy'}
        </button>
      </div>
      <pre className="max-h-64 overflow-auto p-4 font-mono text-sm leading-relaxed text-emerald-100/90 whitespace-pre-wrap">
        {query || '—'}
      </pre>
    </div>
  );
}
