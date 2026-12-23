# Shared demo verification

23 December 2026. The standard suite passed 121 tests, the separate Lab1EvidenceIT suite passed 5 and Vitest passed 13. The 139 automated tests overlap with the 12 multi-user scenarios. The earlier 111, 112 and 128 counts refer to dated baselines.

## Requirements and scope

The online profile serves a gated classroom demo from one Spring Boot process and a file-backed H2 database. The standard local profile retains disposable in-memory data. Use independent browser contexts for separate logins.

## SRS extension

Sessions and isolation require an authenticated identity for each cart. Access follows the customer, owner and administrator hierarchy. Stock must stay nonnegative. Each accepted reservation deducts one serving. Cancellation returns only the servings held by that order.

## Consistency rules

An owner edit carries the version read from the catalog. A stale version returns 409. The online client retries one interrupted add with the same UUID. The server stores the receipt with the reservation. A new click creates a new key.

## Test plan

Start with an isolated seed database, two customer accounts, one owner and one administrator. Drive Microsoft Edge with Playwright and issue real HTTP requests through the local gateway. Use concurrent barriers in MockMvc tests. Stop and restart the JVM against the same file.

## Exit criteria

Require all twelve scenarios to match the expected state, including quantities after rejection, cancellation and restart. Require zero failures or skips in the automated suites. Keep the general release on hold pending broader validation.

## How to repeat

Build the online demo using the source README. Run node e2e/multi.mjs from food-delivery-frontend. It starts isolated services on 18141 and 18142. It never targets the shared classroom database.

## Evidence boundary

The 22 December run used separate Edge sessions on one computer. The 23 December public smoke check reached the sign-in page, authenticated a customer and loaded 20 dishes. It did not measure throughput or involve four physical devices.

## Traceability and execution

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

## Findings

| Defect | Case | Severity | Initial result | Fix and retest | Status |
| --- | --- | --- | --- | --- | --- |
| DEF-14 | MU-09 | High | After restart the role reader rejected the persisted value Role.2. The first sign-in failed. | Map role and order status explicitly to VARCHAR. The seeded login worked on the next run. | Passed on fresh DB |
| DEF-15 | MU-09 | High | Register, stop the server immediately, then sign in after restart. Expected 200, got 401. | Set H2 WRITE_DELAY=0. Repeat with a new account and the same data directory. Login returned 200 and stock stayed at 7. | Passed on fresh DB |
