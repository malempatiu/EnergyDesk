# EnergyDesk App Shell & Navigation

## Goal
Implement the persistent application shell, top header, navigation bar, and route placeholders based on the reference design—**without backend integration, state management, or page functionality**.

## 1. Persistent Top Header
- **Left:** Brand logo icon + `EnergyDesk` title + `OPERATIONAL WORKSPACE` badge.
- **Center:** Static amber warning pill: *"Unauthenticated Demo Workspace • Actions do not require sign-in • No user accounts"*.
- **Note:** Don't implement right side design that is Static connection status (`Connected: http://localhost:8080/api/v1`), polling indicator (`Background Scheduler: 5s polling active`), and UTC timestamp placeholder.

## 2. Navigation Bar
Horizontal tab bar directly beneath the top header with active route styling (highlight/underline):
- `Overview` → `/`
- `Auctions` → `/auctions`
- `Bids` → `/bids`
- `Shippers` → `/shippers`
- `Operators` → `/operators`
- `Network Points` → `/network-points`

*(Counts in parentheses are optional static placeholders for the shell.)*

## 3. Main Layout Container
- Full-width, responsive light-gray canvas (`#F8FAFC`) with consistent horizontal padding and max-width.
- Renders a dynamic `<Outlet />` / route view area below the navigation bar.

## 4. Placeholder Routes
Set up client-side routing so clicking any nav tab switches the active state and renders a minimal page title placeholder:
- `/` — Operational Workspace Dashboard
- `/auctions` — Capacity Auctions
- `/bids` — Bids
- `/shippers` — Shippers
- `/operators` — Operators
- `/network-points` — Network Points


## References
- @context/designs/overview.png
- @context/brand.md

## Out of Scope
- API calls, loading/error states, or live polling.
- Functional forms, tables, filters, pagination, or modals.
- Authentication, login, or role-based navigation.