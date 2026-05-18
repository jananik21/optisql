import {
  ArrowRight,
  BarChart3,
  Database,
  Layers,
  Shield,
  Sparkles,
  Workflow,
  Zap,
} from 'lucide-react';
import { Link } from 'react-router-dom';

const features = [
  {
    icon: Sparkles,
    title: 'Rule-based optimization',
    description: 'Detect SELECT *, missing LIMIT, index candidates, and redundant DISTINCT automatically.',
  },
  {
    icon: Shield,
    title: 'Read-only safety',
    description: 'Only SELECT and WITH queries are accepted. DML and DDL are blocked before analysis.',
  },
  {
    icon: BarChart3,
    title: 'Execution insights',
    description: 'PostgreSQL EXPLAIN (ANALYZE, FORMAT JSON) integration for deep plan analysis.',
  },
  {
    icon: Zap,
    title: 'Deterministic rewrites',
    description: 'Get actionable optimized SQL with explicit columns and sensible defaults.',
  },
];

const workflow = [
  { step: '01', title: 'Paste SQL', text: 'Drop your query into the editor.' },
  { step: '02', title: 'Analyze', text: 'Run validation, rules, and scoring.' },
  { step: '03', title: 'Review', text: 'Inspect issues and optimized output.' },
  { step: '04', title: 'Ship', text: 'Apply fixes with confidence.' },
];

const stack = ['Spring Boot', 'JSqlParser', 'PostgreSQL', 'React', 'TypeScript', 'Tailwind CSS'];

export function LandingPage() {
  return (
    <div className="min-h-screen bg-surface">
      <header className="border-b border-surface-border bg-surface/80 backdrop-blur-md">
        <div className="mx-auto flex h-16 max-w-6xl items-center justify-between px-4 lg:px-8">
          <Link to="/" className="flex items-center gap-2">
            <Database className="h-6 w-6 text-brand" />
            <span className="text-xl font-bold">
              Opti<span className="text-brand">SQL</span>
            </span>
          </Link>
          <Link to="/dashboard" className="btn-primary">
            Open Dashboard
            <ArrowRight className="h-4 w-4" />
          </Link>
        </div>
      </header>

      <section className="relative overflow-hidden border-b border-surface-border">
        <div className="pointer-events-none absolute inset-0 bg-[radial-gradient(ellipse_at_top,_var(--tw-gradient-stops))] from-brand/20 via-surface to-surface" />
        <div className="relative mx-auto max-w-6xl px-4 py-24 text-center lg:px-8 lg:py-32">
          <p className="mb-4 inline-flex items-center gap-2 rounded-full border border-brand/30 bg-brand-muted px-4 py-1.5 text-sm text-brand">
            <Sparkles className="h-4 w-4" />
            AI-powered SQL optimization for backend teams
          </p>
          <h1 className="text-4xl font-bold tracking-tight text-white sm:text-5xl lg:text-6xl">
            Ship faster queries.
            <br />
            <span className="bg-gradient-to-r from-brand to-accent bg-clip-text text-transparent">
              Fewer production surprises.
            </span>
          </h1>
          <p className="mx-auto mt-6 max-w-2xl text-lg text-slate-400">
            OptiSQL analyzes your SQL with rule-based checks, deterministic rewrites, and execution
            plan insights — built for engineers who live in the database layer.
          </p>
          <div className="mt-10 flex flex-wrap items-center justify-center gap-4">
            <Link to="/dashboard" className="btn-primary shadow-glow">
              Analyze a query
              <ArrowRight className="h-4 w-4" />
            </Link>
            <a href="#features" className="btn-secondary">
              See features
            </a>
          </div>
        </div>
      </section>

      <section id="intro" className="mx-auto max-w-6xl px-4 py-20 lg:px-8">
        <div className="grid gap-12 lg:grid-cols-2 lg:items-center">
          <div>
            <h2 className="text-3xl font-bold text-white">Built for database practitioners</h2>
            <p className="mt-4 text-slate-400 leading-relaxed">
              OptiSQL bridges the gap between ad-hoc SQL tuning and production-grade observability.
              Paste a query, get structured issues with severity levels, an optimized rewrite, and a
              health score — all through a clean API and dashboard.
            </p>
          </div>
          <div className="card p-6 font-mono text-sm text-slate-300">
            <p className="text-accent">POST /api/v1/query/analyze</p>
            <pre className="mt-4 overflow-x-auto text-slate-400">{`{
  "query": "SELECT * FROM users"
}`}</pre>
          </div>
        </div>
      </section>

      <section id="features" className="border-y border-surface-border bg-surface-raised/50 py-20">
        <div className="mx-auto max-w-6xl px-4 lg:px-8">
          <h2 className="text-center text-3xl font-bold text-white">Everything you need to optimize</h2>
          <p className="mx-auto mt-3 max-w-xl text-center text-slate-400">
            Extensible rules engine, safe validation, and rewrite pipeline.
          </p>
          <div className="mt-12 grid gap-6 sm:grid-cols-2">
            {features.map(({ icon: Icon, title, description }) => (
              <div key={title} className="card p-6 transition hover:border-brand/40">
                <div className="mb-4 flex h-10 w-10 items-center justify-center rounded-lg bg-brand-muted">
                  <Icon className="h-5 w-5 text-brand" />
                </div>
                <h3 className="text-lg font-semibold text-white">{title}</h3>
                <p className="mt-2 text-sm text-slate-400">{description}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="mx-auto max-w-6xl px-4 py-20 lg:px-8">
        <div className="flex items-center gap-3">
          <Workflow className="h-6 w-6 text-accent" />
          <h2 className="text-3xl font-bold text-white">Optimization workflow</h2>
        </div>
        <div className="mt-10 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
          {workflow.map(({ step, title, text }) => (
            <div key={step} className="card p-5">
              <span className="text-2xl font-bold text-brand/60">{step}</span>
              <h3 className="mt-2 font-semibold text-white">{title}</h3>
              <p className="mt-1 text-sm text-slate-400">{text}</p>
            </div>
          ))}
        </div>
      </section>

      <section className="border-t border-surface-border bg-surface-raised/30 py-16">
        <div className="mx-auto max-w-6xl px-4 text-center lg:px-8">
          <Layers className="mx-auto h-8 w-8 text-slate-500" />
          <h2 className="mt-4 text-xl font-semibold text-white">Technology stack</h2>
          <div className="mt-6 flex flex-wrap justify-center gap-3">
            {stack.map((tech) => (
              <span
                key={tech}
                className="rounded-full border border-surface-border bg-surface-overlay px-4 py-1.5 text-sm text-slate-300"
              >
                {tech}
              </span>
            ))}
          </div>
        </div>
      </section>

      <section className="border-t border-surface-border py-20">
        <div className="mx-auto max-w-3xl px-4 text-center lg:px-8">
          <h2 className="text-3xl font-bold text-white">Ready to optimize your SQL?</h2>
          <p className="mt-3 text-slate-400">Jump into the dashboard and analyze your first query.</p>
          <Link to="/dashboard" className="btn-primary mt-8 shadow-glow">
            Go to Dashboard
            <ArrowRight className="h-4 w-4" />
          </Link>
        </div>
      </section>
    </div>
  );
}
