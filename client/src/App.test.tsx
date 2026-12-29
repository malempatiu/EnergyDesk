import { fireEvent, render, screen, within } from '@testing-library/react';
import { createMemoryRouter, RouterProvider } from 'react-router';
import { describe, expect, it } from 'vitest';
import { appRoutes } from './router';

function renderAt(initialPath: string) {
  const testRouter = createMemoryRouter(appRoutes, {
    initialEntries: [initialPath],
  });

  render(<RouterProvider router={testRouter} />);
}

describe('AppShell', () => {
  it('renders the persistent header, warning pill, and excludes right-side status elements', () => {
    renderAt('/');

    const header = screen.getByRole('banner');
    expect(within(header).getByText('EnergyDesk')).toBeInTheDocument();
    expect(within(header).getByText(/Operational Workspace/i)).toBeInTheDocument();
    expect(
      within(header).getByText(
        'Unauthenticated Demo Workspace • Actions do not require sign-in • No user accounts',
      ),
    ).toBeInTheDocument();

    expect(screen.queryByText(/localhost:8080/i)).not.toBeInTheDocument();
    expect(screen.queryByText(/polling active/i)).not.toBeInTheDocument();
    expect(screen.queryByText(/\bUTC\b/)).not.toBeInTheDocument();
  });

  it('switches active navigation state and renders placeholder page titles across all routes', () => {
    renderAt('/');

    const nav = screen.getByRole('navigation', { name: 'Primary' });

    const routeExpectations = [
      { label: 'Overview', heading: 'Operational Workspace Dashboard' },
      { label: 'Auctions', heading: 'Capacity Auctions' },
      { label: 'Bids', heading: 'Bids' },
      { label: 'Shippers', heading: 'Shippers' },
      { label: 'Operators', heading: 'Operators' },
      { label: 'Network Points', heading: 'Network Points' },
    ];

    for (const { label, heading } of routeExpectations) {
      const link = within(nav).getByRole('link', { name: label });
      fireEvent.click(link);

      expect(link).toHaveAttribute('aria-current', 'page');
      expect(screen.getByRole('heading', { level: 1, name: heading })).toBeInTheDocument();

      for (const other of routeExpectations) {
        if (other.label !== label) {
          expect(within(nav).getByRole('link', { name: other.label })).not.toHaveAttribute(
            'aria-current',
          );
        }
      }
    }
  });

  it('renders a fallback heading for unknown routes', () => {
    renderAt('/does-not-exist');

    expect(screen.getByRole('heading', { level: 1, name: 'Page Not Found' })).toBeInTheDocument();
  });
});
