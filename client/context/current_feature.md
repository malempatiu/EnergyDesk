# Current Feature

<!-- Feature Name -->

## Status

<!-- Not Started|In Progress|Completed -->

Not Started

## Goals

<!-- Goals & requirements -->

## Notes

<!-- Any extra notes -->

## History

<!-- Keep this updated. Earliest to latest -->

- **2026-12-27: Project Setup (Completed).** Set up React, TypeScript, Vite and Tailwind with ESLint, Prettier and Vitest; a single `App` component shows `EnergyDesk`. `App.tsx`, `index.css` and the test setup sit directly in `src/`. TypeScript is held at 6.0 and jsdom at 29 for compatibility. Format check, lint, type check, test and build passed.
- **2026-12-29: EnergyDesk App Shell & Navigation (Completed).** Installed `react-router` and `lucide-react`, added `brand.md` color/font tokens (`Roboto` and `Roboto Mono`) with the `#F8FAFC` canvas in `index.css`, built the persistent `AppShell` (Midnight Navy header with brand mark, `OPERATIONAL WORKSPACE` badge, and centered static amber warning pill; right-side status/polling/UTC elements intentionally excluded; Deep Navy horizontal `<nav>` bar with active route highlight/underline), and wired placeholder routes for `/`, `/auctions`, `/bids`, `/shippers`, `/operators`, `/network-points`, plus a fallback `Page Not Found` route. Format check, lint, typecheck, tests (3/3), build, and headless Chromium visual checks (`1440×900`, `1024×768`, `390×844`) passed. Committed on `feature/app-shell-navigation` (merge/push deferred).
- **2026-12-29: Operators Page UI (Completed).** Added TanStack Query, React Hook Form, Zod, and MSW, plus shared API/query/date utilities (`src/lib/`, `src/app/providers.tsx`), `.env.example`, and the Vite `/api` dev proxy. Built `ParticipantDirectoryHeader` (Shippers/Operators tabs with live operator count), reusable zero-based `Pagination` (5 items/page), `OperatorRegistrationForm` (client validation, pending state, Clear Form, 409 conflict/400 field-error/500 handling with preserved input, and query invalidation), and `OperatorsTableCard` (unsorted server-paginated table with loading, empty, out-of-range page, and retryable error states). Wired live operator counts into `AppShell` navigation sharing the `page=0, size=5` cache entry. Fixed empty-state stray `0` render bug during review. Format check, lint, typecheck, tests (12/12), and build passed. Committed and pushed on `feature/operators-page-ui` (ready for PR merge into `master`).
- **2026-12-31: Restructure `src/` Directory Layout (Completed).** Reorganized `src/` to `components/`, `features/`, `lib/`, `pages/`, and root entry files (`App.tsx`, `main.tsx`, `index.css`, `router.tsx`, `setup.ts`). Moved route-level pages and co-located tests into subfolders under `src/pages/` (`src/pages/operators/OperatorsPage.tsx`, `src/pages/operators/OperatorsPage.test.tsx`, `src/pages/placeholder/PlaceholderPage.tsx`), inlined `QueryClientProvider` from `src/app/providers.tsx` into `src/App.tsx`, removed empty `src/app/` and `src/features/operators/pages/` directories, and updated Section 3 of `context/tech_stack.md`. Stayed on `Coding-Agent-Harness` because existing uncommitted context edits were present; commit deferred pending permission.
