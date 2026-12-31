# EnergyDesk MVP Frontend — Product Intent

## 1. Product vision

Build a responsive web application for operating the EnergyDesk gas-transportation capacity-auction platform. The frontend is an operational workspace over the existing EnergyDesk REST API. It allows users to maintain participating companies and network points, create and publish capacity auctions, and review and manage bids while an auction is open.

EnergyDesk models capacity auctions in a gas transportation market:

- Network operators manage gas network points.
- Network points represent gas `ENTRY` or `EXIT` locations.
- Operators create capacity auctions for a network point.
- Each auction has a bidding window, a separate capacity booking period, and a fixed available capacity.
- Shippers submit bids against open auctions.
- Auction and bid lifecycle information is exposed through the REST API.

The application is an administrative/operational interface, not a trading engine. Auction allocation results, physical gas flow, and gas nominations are outside the current product scope.

## 2. Intended users and access model

The domain has two main participant types: **operators** and **shippers**. The first frontend version provides a shared operational interface for managing the entities and their auction/bid activity.

The backend currently has **no authentication or authorization**. The frontend must therefore:

- Not implement fake sign-in, user accounts, roles, or permission-based navigation.
- Not imply that actions are protected by a logged-in identity.
- Clearly communicate the unauthenticated/demo limitation where ownership matters, especially when updating a bid.
- Avoid treating a client-supplied `shipperId` as proof of identity. The backend currently receives that ID as a request parameter and checks that it matches the bid owner; it does not derive it from an authenticated principal.

A future authentication design is a separate backend/product decision.

## 3. Product goals

1. Give users a clear overview of the current auction platform data.
2. Register and browse shippers.
3. Register and browse network operators.
4. Create and browse operator-owned `ENTRY` and `EXIT` network points.
5. Create auction drafts, inspect their details, and publish eligible drafts.
6. Browse bids, inspect bid details, submit bids to open auctions, and update eligible bids.
7. Reflect server-side auction lifecycle transitions in the UI.
8. Make validation failures, business conflicts, and unsupported capabilities understandable to users.

## 4. Application navigation and pages

Use a persistent application shell with clear navigation. The suggested primary navigation is:

- Overview
- Auctions
- Bids
- Shippers
- Operators
- Network Points (optional as a direct global navigation item; network points must also be accessible from operator details)

Suggested routes (adapt to the chosen router and existing repository conventions):

| Route | Page / purpose |
|---|---|
| `/` | Overview dashboard |
| `/auctions` | Paginated auction list with status filter |
| `/auctions/new` | Create an auction draft |
| `/auctions/:auctionId` | Auction details and publish action where applicable |
| `/bids` | Paginated bid list |
| `/bids/:bidId` | Bid details and update action where applicable |
| `/shippers` | Paginated shipper list and registration |
| `/operators` | Paginated operator list and registration |
| `/operators/:operatorId` | Operator information and its paginated network points |
| `/network-points` | Paginated list of network points across operators |

A shipper-detail route is not required: the API supports listing and creating shippers but does not expose a get-by-ID operation. An operator detail view can be based on the `operator` embedded in the operator-network-points response.

## 5. Functional requirements by area

### 5.1 Overview dashboard

Provide a concise snapshot, not an analytics or allocation dashboard.

- Show total counts using the pagination metadata returned by the relevant list endpoints: auctions, bids, shippers, operators, and network points.
- Show the number of open auctions using the supported auction `status=OPEN` filter.
- Link each metric to its corresponding list page.
- Do not display revenue, allocated capacity, allocation results, physical flows, nominations, or other values that the API does not provide.
- Do not label unsorted API results as “latest” or “newest”. The list endpoints do not document a sort parameter.
- Handle partial dashboard failure: a failed metric should show an unavailable state without preventing the rest of the dashboard from rendering.

### 5.2 Shippers

**List page**

- Display company name, email, address, phone, and registration date when returned.
- Use server pagination and the `totalShippers`, `currentPage`, `totalPages`, `isFirstPage`, and `isLastPage` metadata.
- Do not imply that the endpoint supports server-side search or sorting.

**Register shipper**

- Provide a form for `companyName`, `address`, `email`, and `phone`.
- Required fields and validation constraints:
  - `companyName`: required, 3–255 characters.
  - `address`: required, 5–255 characters.
  - `email`: required, valid email format.
  - `phone`: required, 3–16 characters.
- On success, show confirmation and refresh the shipper list.
- Handle `400` validation failures and `409` duplicate-email conflicts with a useful message.

There is no documented update, delete, or get-shipper-by-ID endpoint.

### 5.3 Operators

**List page**

- Display company name, email, address, phone, and registration date when returned.
- Use server pagination and the operator pagination metadata.

**Register operator**

- Provide a form for `companyName`, `address`, `email`, and `phone`.
- All four fields are required. The OpenAPI schema specifies non-empty strings but does not define the same maximum lengths as the shipper schema; do not invent strict maximum lengths.
- Handle `400` validation failures and `409` conflicts.
- On success, show confirmation and refresh the operator list.

**Operator detail and network points**

- Load the operator and its network points through the operator-network-points endpoint.
- Show operator contact details and a paginated list of its network points.
- Provide an action to create a network point for this operator.

There is no documented operator update or delete endpoint.

### 5.4 Network points

**Global list**

- Display network point name, country, point direction (`ENTRY` or `EXIT`), gas type, flow unit, owning operator, and creation date when returned.
- Support server pagination.
- Do not imply that global listing supports filtering by operator, point direction, country, or gas type; these filters are not documented.

**Create network point from an operator**

- The operator must be selected by route/context; send its UUID as the `operatorId` path parameter.
- Required fields:
  - `name`: 5–255 characters.
  - `country`: 2–60 characters.
  - `flowUnit`: 2–10 characters.
  - `typeOfGas`: 2–10 characters.
  - `pointType`: `ENTRY` or `EXIT`.
- Explain the direction in the UI: `ENTRY` accepts gas into the network; `EXIT` delivers gas out of the network.
- Handle `400` validation errors, `404` when the operator does not exist, and `409` data-integrity conflicts.
- On success, refresh the operator's network-point query and the global network-point list when relevant.

There is no documented update or delete endpoint for network points.

### 5.5 Auctions

**Auction list**

- Display title, status, available capacity, minimum bid price, bidding opening/closing times, capacity booking start/end times, and network point summary.
- Support the server-side status filter with the exact values `DRAFT`, `SCHEDULED`, `OPEN`, `CLOSED`, and `ALLOCATED`.
- Use server pagination and the auction pagination metadata.
- Do not add a server-side sort control or search box unless a future API version supports it. If a client-side quick filter is ever added, label it clearly as applying only to the currently loaded page.

**Create auction draft**

Provide a form for all required fields:

- `title`: required property; maximum 150 characters. The schema allows a zero-length string, so the UI should request a meaningful title without claiming the API enforces a non-empty value.
- `availableCapacity`: required positive decimal, up to 12 integer digits and 3 decimal places.
- `minimumBidPrice`: required positive decimal, up to 12 integer digits and 4 decimal places.
- `openingTime`: required date-time; must be now or in the future.
- `closingTime`: required date-time; must be after `openingTime`.
- `capacityStartTime`: required date-time; must be after the bidding window closes.
- `capacityEndTime`: required date-time for the end of the capacity booking period. The frontend should check that it is later than `capacityStartTime` as a basic consistency rule; the supplied contract does not explicitly describe this particular server-side validation.
- `networkPointId`: required UUID for an existing network point.

The form should select from actual network points returned by the API and show the selected point's name, direction, country, gas type, and flow unit to help the user confirm the context. The API does not expose a combined network-point lookup endpoint, so use the global paginated network-point endpoint and its pagination where necessary.

The backend validates that the bidding window is valid, capacity booking starts after bidding closes, and the capacity period does not overlap another auction for the same network point. The frontend should catch obvious date/value errors, but the backend remains authoritative for overlap and business validation.

Creating an auction returns a `DRAFT` auction. Do not automatically publish it.

**Auction details and publish action**

- Load details by auction UUID.
- Display auction fields, lifecycle status, and the associated network point.
- Show the Publish action only when the current status is `DRAFT`.
- Publishing calls the publish endpoint. The server returns `SCHEDULED` when the opening time is in the future, or `OPEN` when bidding can start immediately.
- Handle `404` and `409` publish conflicts and preserve the returned server message.
- Do not expose a manual close action: no such endpoint is documented.
- Do not expose an allocation action or allocation results: allocation is not implemented.

**Lifecycle refresh**

The backend README states that a scheduler runs every five seconds and transitions auctions from `SCHEDULED` to `OPEN`, then from `OPEN` to `CLOSED`. Refresh an open/scheduled auction detail view periodically (approximately every five seconds while the page is active) so the displayed state can follow server transitions. Stop or reduce polling for terminal/inactive states. Do not simulate transitions in the browser; the server is authoritative.

The OpenAPI status enum includes `ALLOCATED`, but allocation is outside the current implementation scope. Display the status defensively if the backend ever returns it; do not infer an allocation workflow.

### 5.6 Bids

**Bid list**

- Display bid ID, requested/required capacity, bid price, submitted time, updated time, auction title/status, and shipper name.
- Use server pagination.
- The API returns auction and shipper data embedded in each bid detail item.
- The endpoint does not document server-side filtering by auction, shipper, or status, or any sorting. Do not present these as complete server-side filters.

**Submit bid**

- Make bid submission available from an `OPEN` auction detail view or a dedicated form that requires selection of an open auction.
- Require an existing shipper and an open auction.
- Send `auctionId`, `shipperId`, `requestedCapacity`, and `bidPrice`.
- `requestedCapacity` must be greater than zero, must not exceed the auction's available capacity, and supports up to 12 integer digits plus 3 decimal places.
- `bidPrice` must be greater than zero, must be at least the auction's minimum bid price, and supports up to 12 integer digits plus 4 decimal places.
- The backend also rejects duplicate bids by the same shipper for the same auction.
- Show the auction's available capacity, flow unit, and minimum bid price next to the form.
- Handle `400` validation/limit failures, `404` missing auction or shipper, and `409` when the auction is not open, a duplicate bid exists, or a conflict occurs.

**Bid detail and update**

- Load a bid by UUID and display its associated auction and shipper.
- Allow an update only while the associated auction is `OPEN`.
- Update payload contains `requestedCapacity` and `bidPrice`.
- The update endpoint additionally requires `shipperId` as a query parameter. Use the `shipper.id` from the loaded bid as the value for this current API contract and show which shipper the request is being submitted for. Do not describe this as authentication or proof of ownership.
- Apply the same capacity and price limits as bid submission. The server verifies that the supplied shipper owns the bid and that the auction is open.
- The original `submittedAt` remains unchanged; `updatedAt` is refreshed by the backend.
- Handle `400`, `404`, and `409`, including ownership, non-open auction, and optimistic-locking conflicts. On a conflict, refresh the bid detail and let the user review the current server state before retrying.

**API naming detail**

The bid create/update request uses the field `requestedCapacity`, while bid response DTOs expose `requiredCapacity`. Preserve this difference at the API boundary. Do not silently rename either wire-format field.

## 6. API capability reference

All paths below are relative to `http://localhost:8080` and use the `/api/v1` prefix. The OpenAPI contract is authoritative for exact request and response schemas.

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/api/v1/auctions?page=&size=&status=` | List auctions; optional status filter |
| `POST` | `/api/v1/auctions` | Create auction draft |
| `GET` | `/api/v1/auctions/{auctionId}` | Get auction details and network point |
| `PATCH` | `/api/v1/auctions/{auctionId}/publish` | Publish a draft auction |
| `GET` | `/api/v1/bids?page=&size=` | List bids with auction and shipper details |
| `POST` | `/api/v1/bids` | Submit a bid |
| `GET` | `/api/v1/bids/{bidId}` | Get bid details |
| `PATCH` | `/api/v1/bids/{bidId}?shipperId=` | Update a bid |
| `GET` | `/api/v1/shippers?page=&size=` | List shippers |
| `POST` | `/api/v1/shippers` | Register a shipper |
| `GET` | `/api/v1/operators?page=&size=` | List operators |
| `POST` | `/api/v1/operators` | Register an operator |
| `GET` | `/api/v1/network-points?page=&size=` | List network points across operators |
| `GET` | `/api/v1/operators/{operatorId}/network-points?page=&size=` | Get an operator and its paginated network points |
| `POST` | `/api/v1/operators/{operatorId}/network-points` | Create a network point for an operator |

### Important API behavior

- List endpoints use zero-based page indexes. The backend normalizes missing/negative page values to page `0`.
- Default page size is `10`; non-positive sizes normalize to `10`; values above `100` are capped at `100`.
- List results are unsorted by default. No sort parameter is documented.
- Only the auction list exposes a filter (`status`).
- Most list responses return a collection plus totals and page metadata. Use the server's metadata rather than guessing whether another page exists.
- Error responses use `ErrorDto` with `message` and `status` fields where documented.
- Numeric capacity and price fields are represented as strings in the schemas. Keep them as strings in TypeScript DTOs and request payloads.
- All date-time fields are ISO date-time strings representing UTC timestamps in the API contract.

## 7. Explicit non-goals and unsupported capabilities

Do not build or imply the following in this frontend version:

- Authentication, sign-in, user management, roles, or authorization.
- CRUD operations that the API does not expose: no delete operations, and no update operations for shippers, operators, or network points.
- Get-by-ID pages for shippers or operators (except operator details embedded in the operator-network-points response).
- Auction manual close, cancel, reopen, or allocation operations.
- Allocation ranking, allocation results, awarded capacity, or settlement.
- Physical gas nominations, pipeline flow, or operational telemetry.
- Server-side search or sorting for any list endpoint.
- Server-side bid filtering by auction, shipper, or status.
- Complete per-auction or per-shipper bid history endpoint. The global paginated bids endpoint is the only documented bid-list operation.
- WebSockets, server-sent events, or live updates; poll the API where specified instead.

## 8. UX and interaction requirements

- Use a clean, professional enterprise interface appropriate for operational/financial data.
- Prioritize readable data tables, clear status badges, compact summaries, and predictable forms.
- Provide responsive navigation and layouts for desktop, tablet, and mobile widths.
- Each page must distinguish initial loading, background refetching, empty results, API failure, validation failure, and successful mutation states.
- Provide confirmation feedback after successful create, publish, bid-submit, and bid-update operations.
- Disable submit buttons while a mutation is pending and prevent accidental duplicate submissions.
- Keep entered form values when a request fails so users can correct or retry.
- Display dates/times in the user's local timezone while keeping the UTC meaning clear in labels/help text where scheduling matters.
- Display capacity and price values with their relevant unit/context; do not invent a currency or price unit if the API/domain documentation does not specify one.
- Provide keyboard-accessible controls, visible focus states, semantic labels, and accessible error messaging.

## 9. Acceptance criteria

The first usable release is complete when:

1. A user can navigate the application and see an overview backed by real API totals.
2. A user can list and register shippers and operators.
3. A user can browse all network points, inspect an operator's network points, and create a point for that operator.
4. A user can list auctions, filter by supported lifecycle status, create a draft, inspect its details, and publish a draft.
5. Auction detail pages reflect backend lifecycle transitions without locally simulating them.
6. A user can list bids, inspect bid details, submit a bid to an open auction, and update an eligible bid.
7. Forms validate documented constraints and handle backend validation and conflict responses.
8. Server pagination is respected, including zero-based page numbering and server metadata.
9. The UI does not claim to support undocumented API functionality.
10. The application is responsive, keyboard accessible, type-safe, tested, and documented according to `tech_stack.md` and `standards.md`.

## 10. Delivery approach

Implement one vertical slice at a time:

1. Application shell, routing, API client, query client, shared UI states, and pagination.
2. Shippers and operators (list and create).
3. Network points (global list, operator detail list, create for operator).
4. Auctions (list, status filter, draft creation, detail, publish, lifecycle refresh).
5. Bids (list, detail, submit, update).
6. Overview dashboard, cross-page refinements, accessibility, responsive checks, and final test pass.

The order can be adjusted to fit the current repository, but each slice must be connected to the real API and include its loading/error/empty states before being considered complete.
