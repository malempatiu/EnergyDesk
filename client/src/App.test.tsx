import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, within } from '@testing-library/react';
import { HttpResponse, http } from 'msw';
import { setupServer } from 'msw/node';
import { createMemoryRouter, RouterProvider } from 'react-router';
import { afterAll, afterEach, beforeAll, describe, expect, it } from 'vitest';
import { appRoutes } from './router';

const server = setupServer(
  http.get('http://localhost:8080/api/v1/operators', () =>
    HttpResponse.json({
      operators: [
        {
          id: 'f2415567-74b5-4682-a5df-857b6d9529b3',
          companyName: 'GTN GmbH',
          email: 'info@gtn.de',
          address: 'Hauptstraße 15, Leipzig, Germany',
          phone: '+49301234567',
          createdAt: '2026-12-20T17:26:07.484264Z',
        },
      ],
      totalOperators: 14,
      totalPages: 3,
      currentPage: 0,
      isLastPage: false,
      isFirstPage: true,
    }),
  ),
);

beforeAll(() => server.listen({ onUnhandledFrame: 'error' }));
afterEach(() => server.resetHandlers());
afterAll(() => server.close());

function renderAt(initialPath: string) {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: { retry: false },
      mutations: { retry: false },
    },
  });

  const testRouter = createMemoryRouter(appRoutes, {
    initialEntries: [initialPath],
  });

  render(
    <QueryClientProvider client={queryClient}>
      <RouterProvider router={testRouter} />
    </QueryClientProvider>,
  );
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

  it('switches active navigation state, displays operator count when available, and renders route headings', async () => {
    renderAt('/');

    const nav = screen.getByRole('navigation', { name: 'Primary' });
    expect(
      await within(nav).findByRole('link', { name: /Operators\s*\(14\)/ }),
    ).toBeInTheDocument();

    const routeExpectations = [
      { label: /^Overview$/, heading: 'Operational Workspace Dashboard' },
      { label: /^Auctions$/, heading: 'Capacity Auctions' },
      { label: /^Bids$/, heading: 'Bids' },
      { label: /^Shippers$/, heading: 'Shippers' },
      { label: /^Operators/, heading: 'Participant Directory' },
      { label: /^Network Points$/, heading: 'Network Points' },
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
