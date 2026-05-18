import { Database, Menu } from 'lucide-react';
import { Link, useLocation } from 'react-router-dom';

interface NavbarProps {
  onMenuClick?: () => void;
}

export function Navbar({ onMenuClick }: NavbarProps) {
  const location = useLocation();

  return (
    <header className="sticky top-0 z-40 border-b border-surface-border bg-surface/80 backdrop-blur-md">
      <div className="flex h-14 items-center justify-between px-4 lg:px-6">
        <div className="flex items-center gap-3">
          {onMenuClick && (
            <button
              type="button"
              onClick={onMenuClick}
              className="rounded-lg p-2 text-slate-400 hover:bg-surface-overlay lg:hidden"
              aria-label="Open menu"
            >
              <Menu className="h-5 w-5" />
            </button>
          )}
          <Link to="/" className="flex items-center gap-2">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-brand-muted">
              <Database className="h-4 w-4 text-brand" />
            </div>
            <span className="text-lg font-semibold tracking-tight">
              Opti<span className="text-brand">SQL</span>
            </span>
          </Link>
        </div>
        <nav className="hidden items-center gap-6 text-sm text-slate-400 md:flex">
          <Link
            to="/dashboard"
            className={location.pathname === '/dashboard' ? 'text-white' : 'hover:text-slate-200'}
          >
            Dashboard
          </Link>
          <Link
            to="/history"
            className={location.pathname === '/history' ? 'text-white' : 'hover:text-slate-200'}
          >
            History
          </Link>
        </nav>
      </div>
    </header>
  );
}
