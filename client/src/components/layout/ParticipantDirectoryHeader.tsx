import { NavLink } from 'react-router';

interface ParticipantDirectoryHeaderProps {
  operatorCount?: number;
  shipperCount?: number;
}

export function ParticipantDirectoryHeader({
  operatorCount,
  shipperCount,
}: ParticipantDirectoryHeaderProps) {
  const tabs = [
    { to: '/shippers', label: 'Shippers', count: shipperCount },
    { to: '/operators', label: 'Operators', count: operatorCount },
  ];

  return (
    <div className="mb-6">
      <h1 className="text-3xl font-bold tracking-tight text-ink">Participant Directory</h1>
      <p className="mt-1.5 text-sm text-neutral-grey">
        Register and manage gas network operators and shippers on the EnergyDesk platform
      </p>

      <nav
        aria-label="Participant Directory sections"
        className="mt-6 flex items-center gap-6 border-b border-line/70"
      >
        {tabs.map(({ to, label, count }) => (
          <NavLink
            key={to}
            to={to}
            className={({ isActive }) =>
              [
                '-mb-px inline-flex items-center gap-1.5 border-b-2 px-1 pb-2.5 text-sm transition-colors focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand',
                isActive
                  ? 'border-brand font-semibold text-ink'
                  : 'border-transparent font-medium text-neutral-grey hover:text-ink',
              ].join(' ')
            }
          >
            <span>{label}</span>
            {count !== undefined ? (
              <span className="font-mono text-xs text-cool-slate">({count})</span>
            ) : null}
          </NavLink>
        ))}
      </nav>
    </div>
  );
}
