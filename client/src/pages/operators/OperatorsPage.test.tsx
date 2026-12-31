import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import { delay, HttpResponse, http } from 'msw';
import { setupServer } from 'msw/node';
import { createMemoryRouter, RouterProvider } from 'react-router';
import { afterAll, afterEach, beforeAll, describe, expect, it } from 'vitest';
import { appRoutes } from '../../router';
import type { OperatorCreateRequestDto, OperatorDto } from '../../features/operators/types';

const API_OPERATORS = 'http://localhost:8080/api/v1/operators';

function makeOperators(count: number): OperatorDto[] {
  return Array.from({ length: count }, (_, index) => {
    const number = index + 1;
    const day = String(number).padStart(2, '0');
    return {
      id: `2a4c6e8f-1001-4a2b-9c3d-5e6f7a8b9c${String(index).padStart(2, '0')}`,
      companyName: `Operator Company ${number} GmbH`,
      email: `dispatch${number}@operator-${number}.example`,
      phone: `+49 201 85${String(index).padStart(2, '0')}`,
      address: `Energy Street ${number}, 45141 Essen`,
      createdAt: `2026-01-${day}T10:30:00Z`,
    };
  });
}

function paginateOperators(all: OperatorDto[], page: number, size: number) {
  const safeSize = Math.min(Math.max(size, 1), 100);
  const safePage = Math.max(page, 0);
  const start = safePage * safeSize;
  const slice = all.slice(start, start + safeSize);
  const totalPages = Math.ceil(all.length / safeSize);

  return {
    operators: slice,
    totalOperators: all.length,
    totalPages,
    currentPage: safePage,
    isFirstPage: safePage === 0,
    isLastPage: totalPages === 0 || safePage >= totalPages - 1,
  };
}

const server = setupServer();

beforeAll(() => server.listen({ onUnhandledFrame: 'error' }));
afterEach(() => server.resetHandlers());
afterAll(() => server.close());

function renderOperatorsPage(initialPath = '/operators') {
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

  return { testRouter, queryClient };
}

function fillRegistrationForm(values: OperatorCreateRequestDto) {
  fireEvent.change(screen.getByLabelText(/Company Name/i), {
    target: { value: values.companyName },
  });
  fireEvent.change(screen.getByLabelText(/Postal Address/i), {
    target: { value: values.address },
  });
  fireEvent.change(screen.getByLabelText(/Contact Email/i), {
    target: { value: values.email },
  });
  fireEvent.change(screen.getByLabelText(/Phone Number/i), {
    target: { value: values.phone },
  });
}

describe('OperatorsPage', () => {
  it('shows loading state, then renders directory table, columns, counts, and zero-based pagination without sort controls', async () => {
    const operators = makeOperators(14);
    const requestedUrls: string[] = [];

    server.use(
      http.get(API_OPERATORS, async ({ request }) => {
        requestedUrls.push(request.url);
        const url = new URL(request.url);
        const page = Number(url.searchParams.get('page') ?? '0');
        const size = Number(url.searchParams.get('size') ?? '5');
        await delay(30);
        return HttpResponse.json(paginateOperators(operators, page, size));
      }),
    );

    renderOperatorsPage();

    expect(screen.getByText('Loading operators...')).toBeInTheDocument();
    expect(screen.getByRole('heading', { level: 1, name: 'Participant Directory' })).toBeVisible();
    expect(
      screen.getByText(
        'Register and manage gas network operators and shippers on the EnergyDesk platform',
      ),
    ).toBeVisible();

    const table = await screen.findByRole('table');
    const headers = within(table)
      .getAllByRole('columnheader')
      .map((th) => th.textContent?.trim());

    expect(headers).toEqual([
      'Company Name',
      'Operator UUID',
      'Email',
      'Phone',
      'Address',
      'Registered Date',
    ]);

    expect(screen.getByText('14 total')).toBeInTheDocument();
    expect(screen.getByText('Showing server results (unsorted, server pagination)')).toBeVisible();
    expect(screen.queryByRole('button', { name: /sort/i })).not.toBeInTheDocument();

    const primaryNav = screen.getByRole('navigation', { name: 'Primary' });
    expect(within(primaryNav).getByRole('link', { name: /Operators\s*\(14\)/ })).toHaveAttribute(
      'aria-current',
      'page',
    );

    const tabsNav = screen.getByRole('navigation', { name: 'Participant Directory sections' });
    expect(within(tabsNav).getByRole('link', { name: /Operators\s*\(14\)/ })).toHaveAttribute(
      'aria-current',
      'page',
    );

    expect(screen.getByText('2026-01-01')).toBeInTheDocument();
    expect(screen.getByText('2a4c6e8f-1001-4a2b-9c3d-5e6f7a8b9c00')).toBeInTheDocument();
    expect(
      screen.getByText((_, element) => element?.textContent === 'Showing 1–5 of 14 operators'),
    ).toBeInTheDocument();
    expect(
      screen.getByText((_, element) => element?.textContent === 'Page 0 of 3'),
    ).toBeInTheDocument();

    const paginationNav = screen.getByRole('navigation', { name: 'Pagination' });
    expect(within(paginationNav).getByRole('button', { name: 'Prev' })).toBeDisabled();
    expect(within(paginationNav).getByRole('button', { name: 'Page 0' })).toHaveAttribute(
      'aria-current',
      'page',
    );
    expect(within(paginationNav).getByRole('button', { name: 'Page 1' })).toBeEnabled();
    expect(within(paginationNav).getByRole('button', { name: 'Page 2' })).toBeEnabled();
    expect(within(paginationNav).getByRole('button', { name: 'Next' })).toBeEnabled();

    // Header count query and Operators page table share page=0&size=5 cache (single fetch)
    expect(requestedUrls).toEqual([`${API_OPERATORS}?page=0&size=5`]);
  });

  it('paginates across zero-based pages and disables Next on the last page', async () => {
    const operators = makeOperators(12);
    server.use(
      http.get(API_OPERATORS, ({ request }) => {
        const url = new URL(request.url);
        const page = Number(url.searchParams.get('page') ?? '0');
        const size = Number(url.searchParams.get('size') ?? '5');
        return HttpResponse.json(paginateOperators(operators, page, size));
      }),
    );

    const { testRouter } = renderOperatorsPage();
    await screen.findByText('Operator Company 1 GmbH');

    const paginationNav = screen.getByRole('navigation', { name: 'Pagination' });
    fireEvent.click(within(paginationNav).getByRole('button', { name: 'Next' }));

    expect(await screen.findByText('Operator Company 6 GmbH')).toBeInTheDocument();
    expect(testRouter.state.location.search).toBe('?page=1');
    expect(
      screen.getByText((_, element) => element?.textContent === 'Showing 6–10 of 12 operators'),
    ).toBeInTheDocument();
    expect(
      screen.getByText((_, element) => element?.textContent === 'Page 1 of 3'),
    ).toBeInTheDocument();
    expect(within(paginationNav).getByRole('button', { name: 'Prev' })).toBeEnabled();

    fireEvent.click(within(paginationNav).getByRole('button', { name: 'Page 2' }));

    expect(await screen.findByText('Operator Company 11 GmbH')).toBeInTheDocument();
    expect(
      screen.getByText((_, element) => element?.textContent === 'Showing 11–12 of 12 operators'),
    ).toBeInTheDocument();
    expect(
      screen.getByText((_, element) => element?.textContent === 'Page 2 of 3'),
    ).toBeInTheDocument();
    expect(within(paginationNav).getByRole('button', { name: 'Next' })).toBeDisabled();
  });

  it('navigates to Shippers when selecting the Shippers tab', async () => {
    server.use(http.get(API_OPERATORS, () => HttpResponse.json(paginateOperators([], 0, 5))));

    renderOperatorsPage();
    const tabsNav = screen.getByRole('navigation', { name: 'Participant Directory sections' });
    fireEvent.click(within(tabsNav).getByRole('link', { name: 'Shippers' }));

    expect(screen.getByRole('heading', { level: 1, name: 'Shippers' })).toBeInTheDocument();
  });

  it('renders an empty state while keeping the registration form available', async () => {
    server.use(http.get(API_OPERATORS, () => HttpResponse.json(paginateOperators([], 0, 5))));

    renderOperatorsPage();

    expect(await screen.findByText('No operators registered yet')).toBeInTheDocument();
    expect(screen.getByText('0 total')).toBeInTheDocument();
    expect(screen.getByText(/Showing 0 of 0 operators/)).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Register Operator' })).toBeEnabled();
  });

  it('renders a directory error state and recovers on Retry', async () => {
    let attempts = 0;
    const operators = makeOperators(2);

    server.use(
      http.get(API_OPERATORS, () => {
        attempts += 1;
        if (attempts === 1) {
          return HttpResponse.json(
            { message: 'Database unavailable', status: 503 },
            { status: 503 },
          );
        }
        return HttpResponse.json(paginateOperators(operators, 0, 5));
      }),
    );

    renderOperatorsPage();

    expect(await screen.findByText('Unable to load operators')).toBeInTheDocument();
    expect(screen.getByText('Database unavailable')).toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: 'Retry' }));
    expect(await screen.findByText('Operator Company 1 GmbH')).toBeInTheDocument();
  });

  it('validates required fields, length rules, and email format without truncating input, and resets via Clear Form', async () => {
    server.use(http.get(API_OPERATORS, () => HttpResponse.json(paginateOperators([], 0, 5))));

    renderOperatorsPage();
    await screen.findByText('No operators registered yet');

    fireEvent.click(screen.getByRole('button', { name: 'Register Operator' }));

    expect(
      await screen.findByText('Company name must be between 3 and 255 characters'),
    ).toBeInTheDocument();
    expect(screen.getByText('Address must be between 5 and 255 characters')).toBeInTheDocument();
    expect(
      screen.getByText('Please enter a valid email address (for example, info@example.com)'),
    ).toBeInTheDocument();
    expect(
      screen.getByText('Phone number must be between 3 and 16 characters'),
    ).toBeInTheDocument();

    const longPhone = '+49 123456789012345';
    fillRegistrationForm({
      companyName: 'AB',
      address: '123',
      email: 'not-an-email',
      phone: longPhone,
    });
    fireEvent.click(screen.getByRole('button', { name: 'Register Operator' }));

    // Value is preserved and not silently truncated
    expect(screen.getByLabelText(/Phone Number/i)).toHaveValue(longPhone);
    expect(screen.getByLabelText(/Company Name/i)).toHaveValue('AB');
    expect(
      await screen.findByText('Phone number must be between 3 and 16 characters'),
    ).toBeVisible();

    fireEvent.click(screen.getByRole('button', { name: 'Clear Form' }));

    expect(screen.getByLabelText(/Company Name/i)).toHaveValue('');
    expect(screen.getByLabelText(/Postal Address/i)).toHaveValue('');
    expect(screen.getByLabelText(/Contact Email/i)).toHaveValue('');
    expect(screen.getByLabelText(/Phone Number/i)).toHaveValue('');
    expect(screen.queryByRole('alert')).not.toBeInTheDocument();
  });

  it('submits a valid operator, shows pending state, clears the form, and refreshes list and counts', async () => {
    const operators = makeOperators(1);
    let capturedBody: OperatorCreateRequestDto | null = null;

    server.use(
      http.get(API_OPERATORS, ({ request }) => {
        const url = new URL(request.url);
        const page = Number(url.searchParams.get('page') ?? '0');
        const size = Number(url.searchParams.get('size') ?? '5');
        return HttpResponse.json(paginateOperators(operators, page, size));
      }),
      http.post(API_OPERATORS, async ({ request }) => {
        capturedBody = (await request.json()) as OperatorCreateRequestDto;
        await delay(50);
        const created: OperatorDto = {
          id: '99999999-aaaa-bbbb-cccc-1234567890ab',
          ...capturedBody,
          createdAt: '2026-12-29T21:00:00Z',
        };
        operators.push(created);
        return HttpResponse.json(created, { status: 201 });
      }),
    );

    renderOperatorsPage();
    await screen.findByText('Operator Company 1 GmbH');

    const payload: OperatorCreateRequestDto = {
      companyName: 'Open Grid Europe GmbH',
      address: 'Kallenbergstraße 5, 45141 Essen, Germany',
      email: 'dispatch@open-grid-europe.com',
      phone: '+49 201 8561',
    };

    fillRegistrationForm(payload);
    fireEvent.click(screen.getByRole('button', { name: 'Register Operator' }));

    expect(await screen.findByRole('button', { name: 'Registering...' })).toBeDisabled();
    expect(screen.getByRole('button', { name: 'Clear Form' })).toBeDisabled();

    expect(
      await screen.findByText('Operator "Open Grid Europe GmbH" has been registered.'),
    ).toBeInTheDocument();

    expect(capturedBody).toEqual(payload);
    expect(screen.getByLabelText(/Company Name/i)).toHaveValue('');
    expect(await screen.findByText('Open Grid Europe GmbH')).toBeInTheDocument();
    expect(screen.getByText('2 total')).toBeInTheDocument();

    const nav = screen.getByRole('navigation', { name: 'Primary' });
    expect(within(nav).getByRole('link', { name: /Operators\s*\(2\)/ })).toBeInTheDocument();
  });

  it('displays server-provided 409 conflict reason and preserves form input', async () => {
    server.use(
      http.get(API_OPERATORS, () => HttpResponse.json(paginateOperators([], 0, 5))),
      http.post(API_OPERATORS, () =>
        HttpResponse.json(
          {
            message: 'Conflicting registration constraint detected for company identifier.',
            status: 409,
          },
          { status: 409 },
        ),
      ),
    );

    renderOperatorsPage();
    await screen.findByText('No operators registered yet');

    const payload: OperatorCreateRequestDto = {
      companyName: 'Fluxys Belgium NV',
      address: 'Avenue des Arts 31, 1040 Brussels',
      email: 'nominations@fluxys.be',
      phone: '+32 2 282 7211',
    };

    fillRegistrationForm(payload);
    fireEvent.click(screen.getByRole('button', { name: 'Register Operator' }));

    expect(await screen.findByText('Registration conflict (409)')).toBeInTheDocument();
    expect(
      screen.getByText('Conflicting registration constraint detected for company identifier.'),
    ).toBeInTheDocument();

    expect(screen.getByLabelText(/Company Name/i)).toHaveValue(payload.companyName);
    expect(screen.getByLabelText(/Contact Email/i)).toHaveValue(payload.email);
  });

  it('associates server 400 validation errors with the matching field and handles unexpected 500 errors', async () => {
    let callCount = 0;
    server.use(
      http.get(API_OPERATORS, () => HttpResponse.json(paginateOperators([], 0, 5))),
      http.post(API_OPERATORS, () => {
        callCount += 1;
        if (callCount === 1) {
          return HttpResponse.json(
            { message: 'Email address was rejected by the server', status: 400 },
            { status: 400 },
          );
        }
        return HttpResponse.json({ message: 'Internal failure', status: 500 }, { status: 500 });
      }),
    );

    renderOperatorsPage();
    await screen.findByText('No operators registered yet');

    const payload: OperatorCreateRequestDto = {
      companyName: 'Snam S.p.A.',
      address: 'Piazza Santa Barbara 7, San Donato Milanese',
      email: 'dispatching@snam.it',
      phone: '+39 02 37031',
    };

    fillRegistrationForm(payload);
    fireEvent.click(screen.getByRole('button', { name: 'Register Operator' }));

    expect(await screen.findByText('Email address was rejected by the server')).toBeInTheDocument();
    expect(screen.getByLabelText(/Contact Email/i)).toHaveAttribute('aria-invalid', 'true');
    expect(screen.getByLabelText(/Company Name/i)).toHaveValue(payload.companyName);

    fireEvent.click(screen.getByRole('button', { name: 'Register Operator' }));

    await waitFor(() => {
      expect(screen.getByText('Registration failed')).toBeInTheDocument();
    });
    expect(screen.getByText('Internal failure')).toBeInTheDocument();
    expect(screen.getByLabelText(/Postal Address/i)).toHaveValue(payload.address);
  });
});
