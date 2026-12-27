# EnergyDesk Frontend — Technology Stack and Coding Standards

This document defines the preferred frontend implementation stack and the engineering standards for the EnergyDesk frontend. If the repository already contains a sound setup, inspect it first and preserve compatible conventions rather than replacing working tooling unnecessarily.

## 1. Required and recommended stack

| Concern | Technology / standard | Guidance |
|---|---|---|
| UI framework | React | Use function components and composition. |
| Language | TypeScript | Enable strict type checking. Avoid `any`. |
| Build tooling | Vite | Use the existing Vite setup or create a standard Vite React + TypeScript app if the repository is empty. |
| Routing | React Router | Use route-level pages and nested layouts where appropriate. |
| Server state | TanStack React Query (`@tanstack/react-query`) | All API-backed data, caching, background refresh, and mutations go through query hooks. |
| Styling | Tailwind CSS | Use utility classes and a consistent design-token approach. Follow the version already installed or select the latest stable compatible release during setup. |
| Forms | React Hook Form + Zod (recommended) | Use schema-driven client validation and typed form values. Keep API validation authoritative. |
| Icons | Lucide React (recommended) | Use a consistent icon set; do not use emoji as interface icons. |
| Unit/component tests | Vitest + React Testing Library | Test behavior and accessible interactions, not implementation details. |
| API mocking in tests | Mock Service Worker (MSW) | Mock HTTP at the network boundary for predictable tests. |
| Browser tests | Playwright (recommended for critical flows) | Cover the primary operator/shipper workflows end to end when browser-test infrastructure is available. |
| Lint/format | ESLint + Prettier | Enforce consistent TypeScript/React rules and formatting. |

Use compatible latest stable package releases when initializing an empty project. Pin exact resolved versions in the lockfile. Do not upgrade major dependencies as an incidental part of an unrelated feature.

## 2. Project setup and package scripts

The package manager should match the existing repository. If no package manager is established, use npm and commit `package-lock.json`.

Provide scripts equivalent to:

```json
{
  "scripts": {
    "dev": "vite",
    "build": "tsc -b && vite build",
    "preview": "vite preview",
    "lint": "eslint .",
    "format": "prettier --write .",
    "format:check": "prettier --check .",
    "typecheck": "tsc -b --pretty",
    "test": "vitest run",
    "test:watch": "vitest"
  }
}
```

Adapt the exact scripts to the installed versions and repository layout. The `build`, `lint`, `format:check`, `typecheck`, and `test` checks should all be runnable in CI.

## 3. Suggested source structure

Use a feature-oriented structure that keeps API logic, query definitions, pages, and feature components together. Adapt names to existing conventions where needed.

```text
src/
  app/
    App.tsx
    router.tsx
    providers.tsx
  components/
    layout/
      AppShell.tsx
      Sidebar.tsx
      PageHeader.tsx
    ui/
      Button.tsx
      Card.tsx
      DataTable.tsx
      FormField.tsx
      Input.tsx
      Select.tsx
      StatusBadge.tsx
      Pagination.tsx
      LoadingState.tsx
      EmptyState.tsx
      ErrorState.tsx
  features/
    dashboard/
      api.ts
      queries.ts
      pages/
    auctions/
      api.ts
      queries.ts
      mutations.ts
      types.ts
      schemas.ts
      components/
      pages/
    bids/
      api.ts
      queries.ts
      mutations.ts
      types.ts
      schemas.ts
      components/
      pages/
    shippers/
      api.ts
      queries.ts
      mutations.ts
      types.ts
      schemas.ts
      components/
      pages/
    operators/
      api.ts
      queries.ts
      mutations.ts
      types.ts
      schemas.ts
      components/
      pages/
    network-points/
      api.ts
      queries.ts
      mutations.ts
      types.ts
      schemas.ts
      components/
      pages/
  lib/
    api-client.ts
    api-error.ts
    query-client.ts
    query-keys.ts
    date-time.ts
    decimal.ts
    formatters.ts
  styles/
    index.css
  main.tsx
```

Keep reusable primitives in `components/ui`. Keep business-specific components within their feature. Avoid creating abstractions until at least two real use cases need them.

## 4. TypeScript standards

- Enable `strict: true` and retain strict null checking.
- Do not use `any`. Use `unknown` at unsafe boundaries and narrow it with type guards.
- Prefer explicit interfaces/types for API DTOs, form values, and important domain unions.
- Model API enums as string unions:
  - `AuctionStatus = 'DRAFT' | 'SCHEDULED' | 'OPEN' | 'CLOSED' | 'ALLOCATED'`
  - `NetworkPointType = 'ENTRY' | 'EXIT'`
- Keep API DTO types faithful to the OpenAPI names and shapes. For example, bid request bodies use `requestedCapacity`, while bid response DTOs use `requiredCapacity`.
- Use `type` aliases for unions and composed types; use `interface` for object contracts when it improves extension/readability. Be consistent within a feature.
- Avoid broad type assertions (`as SomeType`) to silence compiler errors. Validate and narrow data instead.
- Keep components small and focused. Extract a component when it has a clear responsibility or meaningful reuse.
- Prefer named exports for feature components, hooks, and utilities unless the framework convention requires a default export.
- Do not store API DTOs in global mutable state.

If the OpenAPI JSON is checked into the repository, consider generating API types from it using an OpenAPI TypeScript generator. Generated files must be reproducible and should not be hand-edited. If the spec is not available locally, create manually maintained DTOs that mirror it and keep them aligned with the contract.

## 5. API client standards

### Base URL and configuration

- Read the API origin from `VITE_API_BASE_URL`.
- Local default: `http://localhost:8080`.
- API paths include `/api/v1`; the base URL should not accidentally duplicate that prefix.
- Do not hard-code environment-specific API origins in feature components.
- Never put secrets in frontend environment variables. Any `VITE_` variable is exposed to the browser bundle.

Example `.env.example`:

```dotenv
VITE_API_BASE_URL=http://localhost:8080
```

The local backend documents Swagger UI at `http://localhost:8080/api-docs-ui.html` and the OpenAPI JSON at `http://localhost:8080/v1/api-docs`.

### HTTP client

Use the browser's `fetch` API behind one typed API-client module unless the repository already uses a suitable HTTP client. The shared client should:

- Prefix paths with the configured base URL.
- Set `Accept: application/json` and `Content-Type: application/json` for JSON request bodies.
- Serialize query parameters with `URLSearchParams`.
- Handle empty/no-content responses safely.
- Parse JSON errors when possible and expose a normalized `ApiError` containing HTTP status, server message, and optional response details.
- Throw on non-2xx responses so TanStack Query mutation/query error states work correctly.
- Avoid logging personal/contact data or full request bodies in production.

Do not duplicate fetch/error-handling code inside pages or components.

### DTO and decimal rules

The OpenAPI schemas describe auction capacities, minimum prices, requested capacity, and bid prices as strings. Preserve this on both request and response DTOs. Examples may look numeric, but the declared wire type is `string`.

- Do not use JavaScript `number` for monetary/decimal capacity values or arithmetic on them.
- Keep values as strings in form state and API payloads.
- Use a decimal-safe library only when a client-side comparison/calculation is required; otherwise prefer validation of the entered decimal string and let the backend enforce business constraints.
- Follow the contract's precision limits: capacity values allow up to 12 integer digits and 3 decimal places; price values allow up to 12 integer digits and 4 decimal places.
- Do not invent a currency or unit for bid price. Display any unit supplied by domain context; otherwise label it neutrally.

### Date/time rules

- API date-time values are UTC ISO-8601 strings.
- Use timezone-aware values throughout the UI.
- Convert local date/time form values to UTC ISO strings before sending requests.
- Format returned timestamps using `Intl.DateTimeFormat` or a shared date utility.
- Avoid hand-written timezone offsets or ambiguous date parsing.
- Validate relationships between opening, closing, capacity start, and capacity end times before sending, while still displaying backend validation errors.

## 6. TanStack React Query standards

- Create one `QueryClient` in the app providers.
- Use feature-level query hooks for reads and mutation hooks for writes.
- Use a centralized, hierarchical query-key factory. Keys must include every input that changes the response, such as page, page size, status, and resource ID.
- Keep server state in React Query. Use local React state for transient presentation state (open dialog, active tab, unsaved field input not managed by a form, etc.). Do not copy query data into component state without a clear reason.
- Use `useMutation` for create, publish, submit, and update actions.
- Invalidate or update the relevant cached queries after successful mutations. Examples:
  - Create shipper → invalidate shipper list and dashboard count queries.
  - Create operator → invalidate operator list and dashboard count queries.
  - Create network point → invalidate operator network-point query, global network-point query, and dashboard count queries.
  - Create/publish auction → invalidate auction lists, auction detail, and dashboard metrics.
  - Create/update bid → invalidate bid lists, bid detail when applicable, and dashboard metrics.
- Keep pagination and filters in the URL when they represent shareable page state. Reset the page index to zero when a filter changes.
- Use `keepPreviousData`/placeholder-data behavior where supported by the installed TanStack Query version to avoid table flicker between pages.
- Show a distinct background-refetch indicator without removing already-rendered data.
- Avoid refetching every resource continuously. Poll auction details at approximately five-second intervals only while an auction is `SCHEDULED` or `OPEN` and its detail view is active; stop polling for inactive/terminal states.
- Provide bounded retry behavior. Do not blindly retry validation, not-found, or conflict responses.

## 7. Form and validation standards

- Prefer React Hook Form with Zod schemas for non-trivial forms.
- Keep form schemas close to their feature and use types inferred from schemas where appropriate.
- Validate required fields, length limits, email format, decimal syntax/precision, positive values, and date ordering before submitting.
- Treat client validation as usability support, not a replacement for backend validation.
- Map server validation/error messages to the relevant form or a clear form-level message.
- Preserve the user's values after a failed request.
- Disable the submit action while pending and prevent duplicate submissions.
- For selects backed by API data, handle loading, error, empty, and pagination cases. Do not fabricate options.
- Use accessible labels, descriptions, and error associations.

## 8. React and component standards

- Use function components and React hooks.
- Keep components declarative; do not mix networking code into presentation components.
- Prefer composition and feature-level components over large components with many conditional branches.
- Use semantic HTML (`main`, `nav`, `header`, `section`, `form`, `button`, tables) where appropriate.
- Use stable keys for rendered collections.
- Keep event handlers and derived values readable; extract non-trivial calculations into named utilities.
- Do not use `useEffect` to duplicate data fetching already handled by React Query.
- Avoid unnecessary global state libraries. React Query plus local component/form state is sufficient for the current scope.
- Build reusable page patterns for list headers, tables, pagination, status display, and form layouts without over-generalizing.

## 9. Tailwind CSS and visual standards

- Use Tailwind utility classes for layout, spacing, typography, borders, colors, and responsive states.
- Define a small consistent set of design tokens/theme values for primary, neutral, success, warning, danger, border, surface, and muted text colors.
- Prefer readable contrast and restrained status colors. Status must always be conveyed with text, not color alone.
- Keep spacing, radii, control heights, and typography consistent across pages.
- Build responsive layouts from mobile upward; tables may use horizontal scrolling or a clearly designed compact layout on narrow screens.
- Provide visible keyboard focus states and appropriate hover/disabled states.
- Do not use inline styles for ordinary layout or visual styling. Use them only when values are genuinely dynamic and Tailwind classes cannot reasonably express them.
- Avoid excessive one-off arbitrary values; promote repeated values into shared tokens or component styles.
- Use an existing accessible component library if one is already established in the repository. Do not add a second component system unnecessarily.

## 10. Accessibility and localization

- All interactive controls must be keyboard accessible.
- Every form control must have a programmatic label.
- Dialogs must manage focus, support Escape where appropriate, and return focus to the trigger.
- Tables must use proper headers and meaningful captions/labels where needed.
- Errors and asynchronous status changes must be announced appropriately (for example with `aria-live`).
- Do not rely on color, icon shape, or position alone to convey status.
- Format dates and numbers consistently using locale-aware browser APIs.
- Since the API date-time fields are UTC, avoid implying that a local display value is the stored timezone.

## 11. Error handling and user feedback

Normalize API failures in one place. At minimum, the UI should distinguish:

- Network/unreachable API errors.
- `400` validation or invalid business data.
- `404` missing resources.
- `409` business conflicts, duplicate data, bid ownership mismatch, auction state conflict, or optimistic-locking conflict.
- Unexpected server errors.

Use the backend `ErrorDto.message` when available. Provide clear fallback text when the response is empty or not JSON. Do not show stack traces or raw internal exception details to users.

Use consistent success feedback for create, publish, bid submission, and bid update. Do not report success until the API request has succeeded.

## 12. Testing standards

### Unit and component tests

Use Vitest and React Testing Library. Prioritize user-visible behavior:

- Form required-field and precision/date validation.
- Correct request body and query-string construction.
- Pagination and status-filter behavior.
- Loading, empty, error, and mutation-pending states.
- Handling of `400`, `404`, and `409` API responses.
- Conditional publish/update/submit actions based on the current server state.

Use MSW to mock HTTP at the network boundary. Avoid mocking React Query internals or implementation details.

### Critical end-to-end flows

Where Playwright is set up, cover:

1. Register a shipper.
2. Register an operator and create an `ENTRY` or `EXIT` network point for it.
3. Create an auction draft and publish it.
4. Submit a bid to an open auction.
5. Update a bid while its auction remains open.
6. Verify a business conflict is shown without a false success state.

### Required checks before completion

Run the repository's equivalent of:

```bash
npm run lint
npm run typecheck
npm run test
npm run build
```

Run `npm run format:check` when configured. Report any check that could not be run and why.

## 13. Naming and code hygiene

- Use `PascalCase` for React components and component files.
- Use `camelCase` for variables, functions, hooks, and utilities.
- Prefix custom hooks with `use`.
- Use descriptive names that reflect domain language (`auctionStatus`, `networkPointId`, `requestedCapacity`).
- Keep endpoint paths and wire-format field names in the API layer, not scattered across components.
- Avoid abbreviations unless they are established domain terms (API, DTO, UUID, UTC).
- Remove unused imports, dead code, debug logs, and temporary scaffolding before completion.
- Keep documentation and `.env.example` current when configuration or setup changes.
