import { createBrowserRouter, type RouteObject } from 'react-router';
import { AppShell } from './components/layout/AppShell';
import { PlaceholderPage } from './components/layout/PlaceholderPage';
import { OperatorsPage } from './features/operators/pages/OperatorsPage';

export const appRoutes: RouteObject[] = [
  {
    path: '/',
    element: <AppShell />,
    children: [
      { index: true, element: <PlaceholderPage title="Operational Workspace Dashboard" /> },
      { path: 'auctions', element: <PlaceholderPage title="Capacity Auctions" /> },
      { path: 'bids', element: <PlaceholderPage title="Bids" /> },
      { path: 'shippers', element: <PlaceholderPage title="Shippers" /> },
      { path: 'operators', element: <OperatorsPage /> },
      { path: 'network-points', element: <PlaceholderPage title="Network Points" /> },
      { path: '*', element: <PlaceholderPage title="Page Not Found" /> },
    ],
  },
];

export const router = createBrowserRouter(appRoutes);
