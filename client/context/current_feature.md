# Current Feature: Operators Page UI

## Status

In Progress

## Goals

- Integrate the Operators page into the EnergyDesk Participant Directory with header navigation highlighting **Operators** and displaying available record counts beside navigation labels when available.
- Render the **Participant Directory** heading, supporting text ("Register and manage gas network operators and shippers on the EnergyDesk platform"), and **Shippers** / **Operators** tabs with **Operators** active and **Shippers** navigating to the Shippers directory.
- Implement a responsive two-column layout on wide screens (narrower **Register New Operator** form on the left, wider **Registered Operators** table on the right) stacking vertically on narrower screens with horizontal scrolling for the table.
- Build the **Register New Operator** card (**Register Operator Company**) with required fields (**Company Name**, **Postal Address**, **Contact Email**, **Phone Number**), persistent labels, required indicators, guidance text, preserved values on failure, field-level validation (required fields and email format before submission), and no silent truncation.
- Support **Register Operator** (pending state, prevent duplicate submissions, success message, clear form, refresh directory list and counts) and **Clear Form** (reset fields, validation messages, and submission messages).
- Display the conflict info note (mentioning HTTP status **409**) and handle validation rejections, conflict responses (showing server-provided reason without assuming email is the only cause), and unexpected failures with recoverable messages while preserving user input.
- Build the **Registered Operators** card with total count beside the title, informational indicator that records are server-provided, unsorted, and paginated (no sort controls), and table columns in order: Company Name, Operator UUID, Email, Phone, Address, Registered Date (wrapping UUIDs cleanly, consistent human-readable date format).
- Implement pagination displaying 5 operators per page, visible range and total (e.g., "Showing 1–5 of 14 operators"), Previous/numbered/Next controls with current page highlighted and Previous/Next disabled at bounds, retaining zero-based page labels (e.g., Page 0 of 3; buttons 0, 1, 2).
- Cover all user-visible states: loading, populated, empty directory (form remains available), directory error with retry, form validation error, submitting, registration success, and registration conflict/failure.

## Notes

- **Spec source:** `context/features/3-operators-page-ui-spec.md`
- **References:** `context/designs/operators.png`, `context/brand.md`
- **Explicitly excluded:** Editing or deleting operator records; user sign-in, accounts, profiles, or role management; table sorting, search, or filtering controls; bulk registration or bulk actions; auction, network-point, and bid management actions.
- **API and Design Alignment Notes (to confirm before implementation):**
  - **Field length limits:** The design shows stricter length guidance (Company Name: 3–255, Postal Address: 5–255, Phone Number: 3–16) while the API schema currently documents only a minimum length of 1 for those fields without those maximums. Confirm whether the design limits are intended as additional frontend validation before implementing.
  - **Conflict message wording:** The design's conflict note specifically mentions duplicate email, while the documented registration response describes conflicting information more generally. Show the actual server-provided conflict explanation and avoid presenting email as the only possible cause.
  - **Sorting:** The directory endpoint returns paginated results without a sort option; do not imply the table is sorted or add sorting controls.
  - **Pagination indexing:** Backend and supplied design both use zero-based page indexing; retain this convention unless the product design is intentionally revised.

## History

<!-- Keep this updated. Earliest to latest -->

- **2026-12-27: Project Setup (Completed).** Set up React, TypeScript, Vite and Tailwind with ESLint, Prettier and Vitest; a single `App` component shows `EnergyDesk`. `App.tsx`, `index.css` and the test setup sit directly in `src/`. TypeScript is held at 6.0 and jsdom at 29 for compatibility. Format check, lint, type check, test and build passed.
- **2026-12-29: EnergyDesk App Shell & Navigation (Completed).** Installed `react-router` and `lucide-react`, added `brand.md` color/font tokens (`Roboto` and `Roboto Mono`) with the `#F8FAFC` canvas in `index.css`, built the persistent `AppShell` (Midnight Navy header with brand mark, `OPERATIONAL WORKSPACE` badge, and centered static amber warning pill; right-side status/polling/UTC elements intentionally excluded; Deep Navy horizontal `<nav>` bar with active route highlight/underline), and wired placeholder routes for `/`, `/auctions`, `/bids`, `/shippers`, `/operators`, `/network-points`, plus a fallback `Page Not Found` route. Format check, lint, typecheck, tests (3/3), build, and headless Chromium visual checks (`1440×900`, `1024×768`, `390×844`) passed. Committed on `feature/app-shell-navigation` (merge/push deferred).
