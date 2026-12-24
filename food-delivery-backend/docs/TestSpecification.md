# Test Specification — Food Delivery Backend

> **24 December 2026 • [SRS V3.0](SRS.md)** — See [pages 58–61](SRS_Food_Delivery_App.pdf#page=58) for the updated traceability tables. The earlier dated test results use their original inputs. A fresh non-test database now has four accounts. Development H2 resets on restart, while the shared profile uses a file.

> **23 December 2026.** The [isolated rerun](MultiUser/Run_2026-12-23/Verification.txt) passed 121 backend, 5 live HTTP and 13 frontend tests. See [12 shared-session scenarios](MultiUser/Run_2026-12-23/results.json) and the [defect review](MultiUser/Defect_review.md). Earlier counts and issue states below describe the dated baseline.

**Group 8** — companion to Test Plan `TP-G8-FDB-2026-001` and [SRS.md](./SRS.md).
Techniques: `EP` = Equivalence Partitioning, `BVA` = Boundary Value Analysis, `EG` = Error Guessing, `SC/BC` = Statement/Branch Coverage.
Priority: `P1` = Critical, `P2` = High, `P3` = Medium.
Revision: 2026-12-18. Existing TS-01–TS-09 identifiers are preserved; TS-10 covers pending-order lookup and TS-11 records demo-data verification separately.

Expected results describe acceptance criteria, not the assertion used by a characterization test. Test evidence and gaps are mapped in [TestCases.md](./TestCases.md); untested designs below are not counted as executed tests.

Where a row describes current HTTP 500 behavior, the related MockMvc test asserts an unhandled `ServletException` and root cause. HTTP 500 is the normal deployed-server consequence, not a response directly asserted by those tests.

---

## 1. User Registration & Lookup

| Field | Value |
|---|---|
| Spec ID | TS-01 |
| Associated SRS Requirements | `FR-01` (register), `FR-02` (duplicate username), `FR-05` (admin lookup), `FR-06` (`/me`), `NFR-03`, `NFR-05` |
| Technique | EP, BVA, EG, SC/BC (duplicate-username branch) |

| TC | Inputs | Expected output (per SRS) | Pass/Fail criteria & Defect Notes | Priority |
|---|---|---|---|---|
| TS-01-1 | New unique username, valid password, name, surname, email | 200 OK, user persisted with `ROLE_CUSTOMER` & encoded password | User retrievable; password not returned in response | P1 |
| TS-01-2 | Duplicate existing username | Rejected (`UsernameAlreadyExistsException` -> 409) | Username count remains 1 (SUT returns 500; see `DEF-02`) | P1 |
| TS-01-3 | Missing/null password or empty fields | Rejected with 400 validation error | Missing-password API path throws `IllegalArgumentException` (DEF-10). Other field combinations are designs without a complete executed matrix | P2 |
| TS-01-4 | `GET /api/user/me` with valid JWT | 200 OK with current user's profile & role | Username and email match JWT subject | P1 |
| TS-01-5 | `GET /api/user/{username}` as `ADMIN` (existing / missing) | 200 OK for existing; 404 for missing | Non-ADMIN caller receives 403 | P2 |

## 2. User Login & JWT Validation

| Field | Value |
|---|---|
| Spec ID | TS-02 |
| Associated SRS Requirements | `FR-03` (login / JWT issuance), `FR-04` (wrong password), `NFR-03`, `NFR-05` |
| Technique | EP, EG, SC/BC (wrong-password & unknown-user branches, JWT filter branches) |

| TC | Inputs | Expected output (per SRS) | Pass/Fail criteria & Defect Notes | Priority |
|---|---|---|---|---|
| TS-02-1 | Correct username + password | 200 OK + signed JWT token | Token authenticates subsequent requests | P1 |
| TS-02-2 | Correct username, wrong password | Rejected (`IncorrectPasswordException` -> 401) | No token issued (SUT returns 500; see `DEF-02`) | P1 |
| TS-02-3 | Non-existent username | HTTP 401; no token | Current `UsernameNotFoundException` is caught by Spring Security -> 403 (`DEF-09`); characterization passes but acceptance fails | P2 |
| TS-02-4 | Protected endpoint with invalid signature, expired, or malformed JWT | 401 Unauthorized (`JwtExceptionResponseDto`) | Handled by `JwtFilter` + `JwtExceptionHandler` | P1 |

## 3. Restaurant CRUD

| Field | Value |
|---|---|
| Spec ID | TS-03 |
| Associated SRS Requirements | `FR-07`..`FR-11` (list/view/add/edit/delete restaurant) |
| Technique | EP, BVA, EG, SC/BC |

| TC | Inputs | Expected output (per SRS) | Pass/Fail criteria & Defect Notes | Priority |
|---|---|---|---|---|
| TS-03-1 | `POST /api/restaurants/add` with valid payload (`OWNER`) | 200 OK, created with generated id | Fields (`id`, `name`, `description`) round-trip | P1 |
| TS-03-2 | `GET /api/restaurants` and `GET /api/restaurants/{id}` (`CUSTOMER`) | 200 OK + JSON list/object | Matches stored records | P1 |
| TS-03-3 | `GET` / `PUT` / `DELETE` non-existent restaurant id | 404 Not Found | Empty body, no mutation | P1 |
| TS-03-4 | `PUT /api/restaurants/{id}/edit` valid id with changed fields (`OWNER`) | 200 OK, fields persisted | Updated values returned and stored | P2 |
| TS-03-5 | `DELETE /api/restaurants/{id}/delete` valid id (`OWNER`) | 200 OK, deleted; subsequent GET -> 404 | Record removed from DB | P2 |
| TS-03-6 | `POST /api/restaurants/add` with empty name | Rejected with 400 validation error | Source inspection: no validation before persistence (`DEF-10`); no direct API test | P3 |

## 4. Dish CRUD

| Field | Value |
|---|---|
| Spec ID | TS-04 |
| Associated SRS Requirements | `FR-12`..`FR-17` (list/view/details/add/edit/delete dish) |
| Technique | EP, BVA, EG, SC/BC |

| TC | Inputs | Expected output (per SRS) | Pass/Fail criteria & Defect Notes | Priority |
|---|---|---|---|---|
| TS-04-1 | `POST /api/dishes/add` valid dish (`name`, `price`, `quantity >= 1`, valid `restaurantId`) as `OWNER` | 200 OK, created | Dish retrievable via `GET /api/dishes/{id}` | P1 |
| TS-04-2 | `GET` / `GET details` / `PUT` / `DELETE` existing dish id | 200 OK per verb; details includes nested `restaurant` | State matches expectation | P1 |
| TS-04-3 | Any CRUD verb on non-existent dish id | 404 Not Found | Status 404 | P1 |
| TS-04-4 | `POST` / `PUT` dish with non-existent `restaurantId` | 404 Not Found (`RestaurantNotFoundException`) | POST has an API characterization; save/update have unit evidence. No direct PUT API test for the invalid restaurant path (`DEF-02`) | P2 |
| TS-04-5 | Non-positive price / negative quantity / empty name | Rejected with 400 validation error; zero stock remains valid | Missing validation is source-inspected (`DEF-10`); this field/boundary matrix is not automated | P3 |

## 5. Add-to-Order

| Field | Value |
|---|---|
| Spec ID | TS-05 |
| Associated SRS Requirements | `FR-18`, `FR-19`, `FR-20`, `NFR-06` |
| Technique | EP, BVA, EG, SC/BC (`quantity <= 0` branch -> `DishOutOfStockException`) |

| TC | Inputs | Expected output (per SRS) | Pass/Fail criteria & Defect Notes | Priority |
|---|---|---|---|---|
| TS-05-1 | Add dish with `quantity > 1` (`CUSTOMER`) | 200 OK; stock decremented by 1 | `stock == N - 1`; dish in pending order | P1 |
| TS-05-2 | Boundary: add dish with `quantity == 1`, then add same dish again | 1st call: 200 OK (stock becomes `0`); 2nd call: HTTP 400 / `DishOutOfStockException` | API characterization checks first-call stock 0 and second-call exception; intended second-call status mapping fails (`DEF-02`) | P1 |
| TS-05-3 | Add dish with `quantity == 0` (out-of-stock) | `DishOutOfStockException` (4xx intended; 500 actual `DEF-02`) | Order unchanged, stock stays 0 | P1 |
| TS-05-4 | Add non-existent dish id | `DishNotFoundException` (404 intended; 500 actual `DEF-02`) | Order unchanged | P2 |
| TS-05-5 | Add same dish twice while `quantity >= 2` | Two units represented; stock decreases by 2 | SUT appends two `List<Dish>` entries. Merged order-line quantities are a design observation (`DEF-07`), not an established SRS acceptance rule | P3 |

## 6. Remove-from-Order

| Field | Value |
|---|---|
| Spec ID | TS-06 |
| Associated SRS Requirements | `FR-21`, `NFR-06` |
| Technique | EP, EG, SC/BC |

| TC | Inputs | Expected output (per SRS) | Pass/Fail criteria & Defect Notes | Priority |
|---|---|---|---|---|
| TS-06-1 | Remove a dish previously added to pending order | 200 OK; dish removed, stock incremented by 1 | `stock == N + 1` | P1 |
| TS-06-2 | Remove a dish **not** present in the pending order | Rejected or no stock change | HTTP 200, empty order and stock unchanged (DEF-01 fixed) | P1 |
| TS-06-3 | Remove non-existent dish id | `DishNotFoundException` (404 intended; unhandled exception `DEF-02`) | Unit orchestration test UT-53 and code inspection; no direct API test of this path | P2 |

## 7. Confirm Order

| Field | Value |
|---|---|
| Spec ID | TS-07 |
| Associated SRS Requirements | `FR-18`, `FR-22`, `NFR-07` |
| Technique | EP, EG, SC/BC (empty-order guard -> `EmptyOrderException`) |

| TC | Inputs | Expected output (per SRS) | Pass/Fail criteria & Defect Notes | Priority |
|---|---|---|---|---|
| TS-07-1 | Confirm pending order containing `>= 1` dish | 200 OK; status == `CONFIRMED` | Status persisted | P1 |
| TS-07-2 | Confirm empty pending order | `EmptyOrderException` (4xx intended; 500 actual `DEF-02`) | Status stays `PENDING` | P1 |
| TS-07-3 | Confirm when user has no pending order (or already `CONFIRMED`) | 404 Not Found | Empty body, no mutation | P2 |

## 8. Cancel Order

| Field | Value |
|---|---|
| Spec ID | TS-08 |
| Associated SRS Requirements | `FR-18`, `FR-23`, `NFR-07` |
| Technique | EP, EG, SC/BC (empty-order guard) |

| TC | Inputs | Expected output (per SRS) | Pass/Fail criteria & Defect Notes | Priority |
|---|---|---|---|---|
| TS-08-1 | Cancel pending order containing `>= 1` dish, including repeated entries | 200 OK; status == `CANCELED`; restore one stock unit for every dish occurrence | Persisted status and stock match all order entries; API test adds the same dish twice and checks restoration | P1 |
| TS-08-2 | Cancel empty pending order | `EmptyOrderException` (4xx intended; 500 actual `DEF-02`) | Status stays `PENDING` | P1 |
| TS-08-3 | Cancel when user has no pending order (or already `CANCELED`) | 404 Not Found | Empty body, no mutation | P2 |

## 9. Security / Role Hierarchy Enforcement

| Field | Value |
|---|---|
| Spec ID | TS-09 |
| Associated SRS Requirements | `FR-05`..`FR-23`, `NFR-03`, `NFR-04` |
| Technique | EP (role x endpoint matrix), EG, SC/BC (`JwtSecurityWebConfig` filter chain + `@PreAuthorize`) |

| TC | Inputs | Expected output (per SRS) | Pass/Fail criteria & Defect Notes | Priority |
|---|---|---|---|---|
| TS-09-1 | `CUSTOMER` accesses browsing & order endpoints | Allowed (200 OK) | Order & catalog operations succeed | P1 |
| TS-09-2 | `CUSTOMER` attempts `POST /api/restaurants/add`, `PUT/DELETE` restaurant/dish, or `POST /api/dishes/add` | 403 Forbidden | **Defect `DEF-08`**: `POST /api/restaurants/add` returns 200 for `CUSTOMER` due to `/api/restaurants/{id}` pattern order; all other OWNER endpoints return 403 | P1 |
| TS-09-3 | `OWNER` manages restaurants and dishes | Allowed (200 OK) | Mutations persisted | P1 |
| TS-09-4 | `OWNER` accesses `CUSTOMER` order endpoints (`GET /api/orders/pending`, etc.) | Allowed (200 OK) via `RoleHierarchy` (`OWNER` implies `CUSTOMER`) | Role inheritance verified | P2 |
| TS-09-5 | `ADMIN` vs `CUSTOMER` accessing `GET /api/user/{username}` | `ADMIN`: 200/404; `CUSTOMER`: 403 Forbidden | `.anyRequest().hasRole("ADMIN")` enforced | P1 |
| TS-09-6 | Unauthenticated request to any protected endpoint (no JWT) | 401 Unauthorized | SUT returns 403 (no `AuthenticationEntryPoint`; see `DEF-09`) | P1 |

## 10. Pending Order Lookup / Creation

| Field | Value |
|---|---|
| Spec ID | TS-10 |
| Associated SRS Requirements | `FR-18` |
| Technique | EP, SC/BC (existing versus absent pending order) |

| TC | Inputs | Expected output (per SRS) | Pass/Fail criteria & Evidence | Priority |
|---|---|---|---|---|
| TS-10-1 | `GET /api/orders/pending` as authenticated CUSTOMER, with/without a pending order | 200; return existing order or create empty PENDING order | API test covers creation; UT-34/UT-35 cover reuse/create. Repeated HTTP lookup is not separately asserted | P1 |

## 11. Demo Data Initialization

| Field | Value |
|---|---|
| Spec ID | TS-11 |
| Associated SRS Requirements | `FR-24`, `NFR-09` |
| Technique | Source inspection; runtime acceptance design |

| TC | Inputs | Expected output (per SRS) | Pass/Fail criteria & Evidence | Priority |
|---|---|---|---|---|
| TS-11-1 | Start with a fresh database and the `test` profile inactive | 4 users, 10 restaurants, 20 dishes; documented roles/credentials | Seed definitions and `@Profile("!test")` inspected. Runtime startup acceptance is not executed by the 111-test suite and is not counted as a TC/UT result | P2 |

## 12. Requirement Coverage Boundaries

| SRS requirement(s) | Specification / evidence |
|---|---|
| FR-01–FR-02, FR-05–FR-06 | TS-01; user API and service tests |
| FR-03–FR-04 | TS-02; login/JWT tests; error deviations DEF-02/DEF-09 |
| FR-07–FR-11 | TS-03; catalog API/unit tests; empty-name acceptance lacks direct API coverage |
| FR-12–FR-17 | TS-04; dish API, domain and application unit tests |
| FR-18 | TS-10-1; creation API test and reuse/create unit tests |
| FR-19–FR-20 | TS-05; order API and dish unit tests |
| FR-21 | TS-06; remove-present and absent-membership API/unit tests; nonexistent-dish removal has unit/source evidence only |
| FR-22 | TS-07; order API/unit tests |
| FR-23 | TS-08; order API/unit tests verify status, empty/no-order rejection, and stock restoration per dish occurrence |
| FR-24 | TS-11-1; source inspection only in this review |
| NFR-01–NFR-02 | Response-time/concurrency targets; no dedicated measurements or concurrent tests |
| NFR-03–NFR-08 | Partial functional/security/integrity evidence in TS-01–TS-10; known defects remain. No claim of exhaustive validation or authorization-matrix testing |
| NFR-09 | TS-11-1; startup seed definitions inspected, runtime acceptance not rerun |
| NFR-10–NFR-13 | Layering/configuration inspected; Java 21 suite/build verified. No full portability or browser CORS test campaign |

---

*End of Test Specification — Group 8.*

## Shared classroom demo

| ID | Requirement | Setup and action | Expected | Observed | Evidence |
| --- | --- | --- | --- | --- | --- |
| MU-01 | Sessions | Sign in together as customer, customer2, owner and admin in separate Edge contexts. | Four distinct accounts with the expected roles. | Two customers, one owner and one admin identified correctly. | Browser and /user/me |
| MU-02 | Stock | Set one serving. Both customers click Add to Order together. | One order line, one refusal and no negative inventory. | HTTP 200 and 400. Stock 0. Cart sizes 1 and 0. | mu02_onlyOneLastPortion |
| MU-03 | Stock | Set stock to 8. Add once from each customer concurrently. | Both succeed. Stock falls by two. | Stock fell from 8 to 6. | mu03_twoCustomersReserveTwoPortions |
| MU-04 | Isolation | Cancel the first order while the second still holds one serving. | Only one serving returns. The second cart is unchanged. | Stock 7. Second cart still holds one portion. | mu04_cancelPreservesOtherCart |
| MU-05 | Isolation | Request pending with a different username parameter. Try an order ID directly as a customer. | The current principal controls the cart. Direct lookup is forbidden. | Only the signed-in account returned. ID route gave 403. | mu05_ignoresAnotherIdentityAndDeniesDirectOrderLookup |
| MU-06 | Stock | Keep the owner's version from stock 8. After two reservations, submit the old version. | Reject stale write and preserve stock 6. | HTTP 409. Stock stayed at 6. | mu06_ownerEditCannotOverwriteReservation |
| MU-07 | Stock | With two separate reservations, cancel both in parallel. | Return two portions exactly once. | Both calls returned 200. Stock went from 6 to 8. | mu07_simultaneousCancellation |
| MU-08 | Isolation | After cancellation send four concurrent reads for one customer. Count rows in the API test. | Every read returns the same pending order. | Four empty reads succeeded. OrderApiTest verified one row. | simultaneousFirstLoadsShareOnePendingOrder |
| MU-09 | Persistence | Register a new account. Stop the process immediately. Restart with the same database and keys. Replay the last add. | Login works. A single portion remains reserved. Stock stays at 7. | Login 200, one portion and seven available after restart. | Browser restart and real HTTP |
| MU-10 | Stock | Send 12 concurrent add requests across two customers with 8 portions available. | Exactly eight accepted. Reject four without a server error. | Eight HTTP 200, four HTTP 400, stock 0. | mu10_fourRequestsCannotOversell |
| MU-11 | Access | Attempt a dish edit as a customer, then look up a user as owner and admin. | Only admin can perform the lookup. Customer cannot edit. | HTTP 403, 403 and 200 respectively. | mu11_customerCannotEditCatalog |
| MU-12 | Retry | Drop the first add response after commit. Retry the same click using the same request key. | Two sends produce one reservation, including on replay after restart. | Two requests, one key, one portion. Stock went from 8 to 7. | mu12_replayIsScopedToUserAndDish |

[Multi-user evidence and limitations](MultiUser/README.md)
