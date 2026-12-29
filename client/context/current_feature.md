# Current Feature: EnergyDesk App Shell & Navigation

## Status

In Progress

## Goals

- Implement the persistent application shell, top header, navigation bar, and route placeholders based on the reference design—without backend integration, state management, or page functionality.
- Build the persistent top header with:
  - Left: brand logo icon, `EnergyDesk` title, and `OPERATIONAL WORKSPACE` badge.
  - Center: static amber warning pill (*"Unauthenticated Demo Workspace • Actions do not require sign-in • No user accounts"*).
- Build a horizontal navigation bar directly beneath the top header with active route styling (highlight/underline) for:
  - `Overview` → `/`
  - `Auctions` → `/auctions`
  - `Bids` → `/bids`
  - `Shippers` → `/shippers`
  - `Operators` → `/operators`
  - `Network Points` → `/network-points`
- Provide a full-width, responsive light-gray main layout container (`#F8FAFC`) with consistent horizontal padding, max-width, and a dynamic `<Outlet />` / route view area below the navigation bar.
- Configure client-side routing so clicking any nav tab switches the active state and renders a minimal page title placeholder:
  - `/` — Operational Workspace Dashboard
  - `/auctions` — Capacity Auctions
  - `/bids` — Bids
  - `/shippers` — Shippers
  - `/operators` — Operators
  - `/network-points` — Network Points

## Notes

- **Spec:** [2-app-shell-ui-spec.md](features/2-app-shell-ui-spec.md)
- **References:** `context/designs/overview.png`, `context/brand.md`
- **Explicit exclusion (header right side):** Do not implement the right-side connection status (`Connected: http://localhost:8080/api/v1`), polling indicator (`Background Scheduler: 5s polling active`), or UTC timestamp placeholder.
- Counts in parentheses on nav tabs are optional static placeholders for the shell.
- **Out of scope:**
  - API calls, loading/error states, or live polling.
  - Functional forms, tables, filters, pagination, or modals.
  - Authentication, login, or role-based navigation.

## History

<!-- Keep this updated. Earliest to latest -->

- **2026-12-27: Project Setup (Completed).** Set up React, TypeScript, Vite and Tailwind with ESLint, Prettier and Vitest; a single `App` component shows `EnergyDesk`. `App.tsx`, `index.css` and the test setup sit directly in `src/`. TypeScript is held at 6.0 and jsdom at 29 for compatibility. Format check, lint, type check, test and build passed.
