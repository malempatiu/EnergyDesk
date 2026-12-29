import { Activity, AlertTriangle } from 'lucide-react';
import { Link, NavLink, Outlet } from 'react-router';
import { useOperatorCountQuery } from '../../features/operators/queries';

interface NavItem {
  to: string;
  label: string;
  end?: boolean;
  countKey?: 'operators';
}

const NAV_ITEMS: NavItem[] = [
  { to: '/', label: 'Overview', end: true },
  { to: '/auctions', label: 'Auctions' },
  { to: '/bids', label: 'Bids' },
  { to: '/shippers', label: 'Shippers' },
  { to: '/operators', label: 'Operators', countKey: 'operators' },
  { to: '/network-points', label: 'Network Points' },
];

export function AppShell() {
  const operatorCountQuery = useOperatorCountQuery();
  const counts: Record<'operators', number | undefined> = {
    operators: operatorCountQuery.data,
  };

  return (
    <div className="flex min-h-screen flex-col bg-page text-ink">
      <header className="w-full bg-navy-dark text-white">
        <div className="mx-auto flex w-full max-w-[1440px] flex-wrap items-center justify-between gap-3 px-4 py-3 sm:px-6 lg:px-8 xl:grid xl:grid-cols-[1fr_auto_1fr]">
          <div className="flex min-w-0 flex-wrap items-center gap-3">
            <Link
              to="/"
              className="flex items-center gap-2.5 rounded-md focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-ice"
            >
              <span className="flex h-8 w-8 shrink-0 items-center justify-center rounded-md bg-brand text-white">
                <Activity className="h-4 w-4" aria-hidden="true" />
              </span>
              <span className="text-lg font-bold tracking-tight text-white">EnergyDesk</span>
            </Link>
            <span className="hidden h-4 w-px bg-slate-blue/40 sm:block" aria-hidden="true" />
            <span className="rounded-sm border border-slate-blue/35 bg-navy/70 px-2 py-0.5 font-mono text-[11px] font-medium tracking-wider whitespace-nowrap text-ice uppercase">
              Operational Workspace
            </span>
          </div>

          <div
            role="note"
            className="flex max-w-full min-w-0 items-center gap-2 rounded-xl border border-amber-400/40 bg-amber-500/10 px-3.5 py-1.5 text-xs font-medium text-amber-200 sm:rounded-full sm:py-1"
          >
            <AlertTriangle className="h-3.5 w-3.5 shrink-0 text-amber-300" aria-hidden="true" />
            <span className="min-w-0">
              Unauthenticated Demo Workspace &bull; Actions do not require sign-in &bull; No user
              accounts
            </span>
          </div>
        </div>
      </header>

      <nav aria-label="Primary" className="w-full bg-navy text-ice">
        <div className="mx-auto flex w-full max-w-[1440px] items-center gap-1 overflow-x-auto px-4 sm:px-6 lg:px-8">
          {NAV_ITEMS.map(({ to, label, end, countKey }) => {
            const count = countKey ? counts[countKey] : undefined;

            return (
              <NavLink
                key={to}
                to={to}
                end={end}
                className={({ isActive }) =>
                  [
                    'inline-flex shrink-0 items-center gap-1.5 border-b-2 px-3.5 py-2.5 text-sm whitespace-nowrap transition-colors focus-visible:outline-2 focus-visible:outline-offset-[-2px] focus-visible:outline-ice',
                    isActive
                      ? 'border-ice bg-white/10 font-medium text-white'
                      : 'border-transparent text-ice/80 hover:bg-white/5 hover:text-white',
                  ].join(' ')
                }
              >
                <span>{label}</span>
                {count !== undefined ? (
                  <span className="font-mono text-xs text-ice/75">({count})</span>
                ) : null}
              </NavLink>
            );
          })}
        </div>
      </nav>

      <main className="w-full flex-1 bg-page">
        <div className="mx-auto w-full max-w-[1440px] px-4 py-6 sm:px-6 sm:py-8 lg:px-8">
          <Outlet />
        </div>
      </main>
    </div>
  );
}
