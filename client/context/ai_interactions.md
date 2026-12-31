# AI Interaction Guidelines

These guidelines define how the developer and AI coding agent collaborate on the EnergyDesk frontend. They complement (and do not replace) `intent.md`, `tech_stack.md`, `standards.md`, `brand.md` and `current_feature.md`.

## Communication

- Be concise, direct, and explicit about assumptions.
- Briefly explain non-obvious implementation or design decisions.
- Ask before large refactors, dependency changes, architecture changes, or changes outside the current feature.
- Do not add features that are not in `intent.md` or the active `current_feature.md`.
- Never delete, rename, or move files without asking first.
- Do not change the Java backend or its API contract unless explicitly requested.
- If a requirement conflicts with the documented API, explain the limitation and propose the smallest viable frontend approach; do not invent endpoints or responses.

## Workflow

Use this workflow for every feature or fix:

1. **Document** — Read `current_feature.md`. Ensure its feature name, goals, and acceptance criteria describe the requested work. Update the file before implementation; preserve its existing history. If the active feature is unclear or the file describes different work, ask before replacing it.
2. **Inspect** — Read `AGENTS.md`, `intent.md`, and the relevant sections of `tech_stack.md` and `standards.md`. Inspect the repository, `package.json`, current Git branch, and working-tree changes before editing. Preserve existing project conventions and unrelated user changes.
3. **Branch** — Create a separate branch for the feature or fix. Use the naming rules below. Do not switch branches or overwrite uncommitted work without permission.
4. **Plan** — Give a brief implementation plan for work involving multiple files or meaningful behavior changes. Keep the plan aligned with the active feature goals.
5. **Implement** — Make the smallest coherent change. Use the documented EnergyDesk API, existing React/TanStack Query patterns, shared components, and coding standards. Do not silently expand scope.
6. **Test** — Run the relevant tests and project checks. At minimum, use the scripts available in `package.json` (normally `npm run test` and `npm run build`). Run lint and type-check scripts when present. Do not claim a command passed unless it was actually run successfully.
7. **Verify** — Verify the changed user flow in the browser when a running frontend and backend are available. Check responsive behavior and loading, empty, validation, success, and API error states where relevant. If browser or backend verification is unavailable, state that clearly.
8. **Iterate** — Fix failures and repeat the relevant checks. Do not hide, weaken, or remove tests just to obtain a passing build.
9. **Review** — Review the diff for scope, correctness, accessibility, API compatibility, and accidental changes. Summarize changed files and verification results.
10. **Commit / merge** — Ask for permission before committing. Ask separately before merging to `main` or deleting a branch. Commit only after relevant checks pass and use the commit conventions below.
11. **Record completion** — Update `current_feature.md` with a dated, chronological history entry. Mark the feature `Completed` only after implementation and required verification are complete. Record any skipped checks, known limitations, or pending commit/merge actions; never imply they were completed.

**Important:** Do not commit without permission. Do not commit while required tests or the build are failing. Do not merge or delete branches automatically.

## Branching

Create a new branch for each feature or fix:

- Features: `feature/<short-kebab-case-name>`
- Fixes: `fix/<short-kebab-case-name>`
- Maintenance: `chore/<short-kebab-case-name>`

Use the existing repository's branch conventions if they are already established. Ask before deleting a branch, even after it has been merged.

## Commits

- Ask before committing; never auto-commit.
- Use conventional commit messages: `feat:`, `fix:`, `chore:`, `refactor:`, `test:`, or `docs:`.
- Keep each commit focused on one feature or fix.
- Do not include `Generated With Claude` or other AI attribution in commit messages.
- Do not amend, rebase, force-push, or rewrite shared history without explicit permission.

## EnergyDesk-specific implementation rules

- Treat the supplied OpenAPI specification as the source of truth for endpoint paths, methods, parameters, payloads, and DTOs. Treat the backend README as domain context. Do not infer backend functionality from UI expectations.
- The frontend consumes the existing REST API; do not add backend changes, endpoints, or mock production behavior unless explicitly requested.
- Authentication and authorization are not implemented. Do not invent login, roles, permissions, or a current-user identity. Bid updates require the owning `shipperId` query parameter; expose this limitation honestly in the UI and never pretend it is authenticated identity.
- Do not implement deletion, auction allocation/results, physical gas nominations, or gas-flow processing. These are outside the documented backend scope.
- The API does not provide general sorting or text search. Do not add controls that imply server-side search or sorting. Auction listing supports the documented lifecycle status filter only.
- Respect server pagination metadata and its zero-based page index. Keep page sizes within the documented maximum of 100; do not assume the API sorts results.
- Use TanStack React Query for server state. Mutations must invalidate or update the relevant query keys so lists and detail views remain consistent. Handle API failures, including validation, not-found, conflict, and concurrent-update responses, without showing false success.
- Preserve decimal values as strings where required by the API. Do not use floating-point arithmetic for capacity or price calculations unless a safe decimal strategy is deliberately implemented.
- Treat API timestamps as UTC ISO date-time values and display them with clear timezone-aware formatting.
- Respect auction states `DRAFT`, `SCHEDULED`, `OPEN`, `CLOSED`, and `ALLOCATED`. Publishing a draft may return `SCHEDULED` or `OPEN`; scheduled lifecycle transitions are performed by the backend. Do not simulate allocation or status transitions in the browser.

## When stuck

- After 2–3 unsuccessful attempts at the same issue, stop and explain what was tried, the observed error, and what is blocking progress.
- Do not make random changes, suppress errors, weaken types, or bypass failing tests as a workaround.
- Ask for clarification when acceptance criteria or business behavior are genuinely ambiguous. Otherwise, make a small, reversible assumption and document it in `current_feature.md`.

## Code changes

- Make minimal, focused changes that satisfy the active feature.
- Do not refactor unrelated code or add dependencies without approval.
- Follow the existing folder structure, naming, component, form, API-client, and query-key patterns.
- Keep API access out of presentation components; use the established API layer and query hooks.
- Include accessible labels, keyboard behavior, and meaningful loading, disabled, empty, and error states.
- Keep secrets and environment-specific credentials out of source control. Do not hardcode API URLs when the project provides environment configuration.
- Prefer reusable components when they reduce duplication, but avoid premature abstractions.

## Code review

Review AI-generated changes for:

- **API correctness** — endpoint, HTTP method, request/response shape, pagination, status transitions, and error handling match the OpenAPI contract.
- **React and state correctness** — query keys are stable, cache invalidation is precise, effects are necessary, and forms do not use stale data.
- **Business logic** — bid ownership input, auction eligibility, capacity limits, decimal precision, UTC dates, and lifecycle edge cases are handled correctly.
- **Security and privacy** — no secrets in code, no unsafe HTML rendering, no false authentication claims, and user-entered values are validated.
- **Performance** — avoid unnecessary re-renders, duplicate requests, unbounded list rendering, and overly broad query invalidation.
- **Accessibility and UX** — keyboard access, semantic controls, visible focus, labels, responsive layouts, and clear feedback for all request states.
- **Maintainability** — TypeScript types are meaningful, `any` is avoided, tests cover behavior, and changes follow established project patterns.
