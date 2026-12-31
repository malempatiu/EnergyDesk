# EnergyDesk Frontend — Technology Stack

This document defines the preferred frontend implementation stack, package scripts, and suggested source structure for the EnergyDesk frontend. For engineering and coding standards, see `standards.md`. If the repository already contains a sound setup, inspect it first and preserve compatible conventions rather than replacing working tooling unnecessarily.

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
  components/
    layout/
      AppShell.tsx
      ParticipantDirectoryHeader.tsx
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
    auctions/
      api.ts
      queries.ts
      mutations.ts
      types.ts
      schemas.ts
      components/
    bids/
      api.ts
      queries.ts
      mutations.ts
      types.ts
      schemas.ts
      components/
    shippers/
      api.ts
      queries.ts
      mutations.ts
      types.ts
      schemas.ts
      components/
    operators/
      api.ts
      queries.ts
      mutations.ts
      types.ts
      schemas.ts
      components/
    network-points/
      api.ts
      queries.ts
      mutations.ts
      types.ts
      schemas.ts
      components/
  lib/
    api-client.ts
    api-error.ts
    query-client.ts
    query-keys.ts
    date-time.ts
    decimal.ts
    formatters.ts
  pages/
    operators/
      OperatorsPage.tsx
      OperatorsPage.test.tsx
    placeholder/
      PlaceholderPage.tsx
  App.test.tsx
  App.tsx
  index.css
  main.tsx
  router.tsx
  setup.ts
```

Keep reusable primitives in `components/ui`. Keep business-specific components within their feature. Avoid creating abstractions until at least two real use cases need them.
