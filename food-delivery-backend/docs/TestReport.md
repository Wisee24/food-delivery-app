# Test Report — Food Delivery App Backend

> **24 December 2026 • [SRS V3.0](SRS.md)** — See [pages 58–61](SRS_Food_Delivery_App.pdf#page=58) for the updated traceability tables. The earlier dated test results use their original inputs. A fresh non-test database now has four accounts. Development H2 resets on restart, while the shared profile uses a file.

> **23 December 2026.** The [isolated rerun](MultiUser/Run_2026-12-23/Verification.txt) passed 121 backend, 5 live HTTP and 13 frontend tests. See [12 shared-session scenarios](MultiUser/Run_2026-12-23/results.json) and the [defect review](MultiUser/Defect_review.md). Earlier counts and issue states below describe the dated baseline.

> **19 December 2026 update.** Earlier failure labels and method names below describe the baseline. Consult [retest outcomes](./Retest_2026-12-19.md) and the [case-to-method review](./G8-27_Ra_soat_AI.csv) for the current build.


> **Backend baseline, 18 December 2026.** The subsequent [browser run](./Lab4_Browser_Evidence.pdf) added DEF-13 (High, open). The baseline [system log](./Lab4_System_Test_Defect_Log.xlsx) and [unit log](./Lab4_Unit_Test_Defect_Log.xlsx) contain 13 entries in total, 12 open. The separate 12 UI designs have 11 Pass and 1 Partial.

## 1. Overview

| Item | Detail |
|---|---|
| Project | Software Testing — Group 8 |
| Application under test | Food-Delivery-App-SpringBoot-master (`food-delivery-backend`), Spring Boot 3.3.3 / Java 21 |
| Scope | User/Auth, Restaurant, Dish, Order — four domain services, Dish application-service unit tests, JWT helper/filter, controllers and H2 integration |
| Test levels executed | 56 isolated unit tests and 55 API integration tests (`@SpringBootTest` + MockMvc + Spring Security Test) |
| Coverage tooling | JaCoCo Maven Plugin 0.8.12; instruction, branch and line counters are separate metrics |
| Latest verification | 18 December 2026 (rechecked after the 19 November documentation baseline) |
| Environment | Windows, Eclipse Adoptium JDK 21.0.8, Maven Wrapper / Maven 3.9.9, in-memory H2, `test` profile |
| Command executed | `.\mvnw.cmd clean test` with Java 21 selected |
| Related documents | [SRS.md](./SRS.md), [TestPlan.md](./TestPlan.md), [TestSpecification.md](./TestSpecification.md), [TestCases.md](./TestCases.md), [UnitTestCases.md](./UnitTestCases.md), [DefectList.md](./DefectList.md), [MidTermReport.md](./MidTermReport.md) |

MockMvc dispatches requests in-process without opening an HTTP server. Selected tests send JWTs; catalog and admin tests using `@WithMockUser` simulate authentication and do not exercise JWT parsing. Source DTO/configuration inspection supplements the assertions; not every field, postcondition or security combination is asserted.

## 2. Automated Test Summary

Results below were checked against the latest nine `target/surefire-reports/TEST-*.xml` files. All 111 tests executed; none failed, errored or skipped.

| Level / Class | Tests run | Passed | Failed | Errors |
|---|---:|---:|---:|---:|
| Unit — `unit.UserServiceImplTest` | 9 | 9 | 0 | 0 |
| Unit — `unit.RestaurantServiceImplTest` | 8 | 8 | 0 | 0 |
| Unit — `unit.DishServiceImplTest` | 13 | 13 | 0 | 0 |
| Unit — `unit.OrderServiceImplTest` | 13 | 13 | 0 | 0 |
| Unit — `unit.DishApplicationServiceImplTest` | 10 | 10 | 0 | 0 |
| Unit — `unit.JwtHelperTest` | 3 | 3 | 0 | 0 |
| **Subtotal (Unit)** | **56** | **56** | **0** | **0** |
| API — `api.UserApiTest` | 14 | 14 | 0 | 0 |
| API — `api.RestaurantDishApiTest` | 25 | 25 | 0 | 0 |
| API — `api.OrderApiTest` | 16 | 16 | 0 | 0 |
| **Subtotal (API Integration)** | **55** | **55** | **0** | **0** |
| **Total** | **111** | **111** | **0** | **0** |

```text
Tests run: 111, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## 3. Code Coverage Report (JaCoCo 0.8.12)

The same run generated `target/site/jacoco/index.html`, `jacoco.xml` and `jacoco.csv`. Values below are derived from the XML counters. JaCoCo analyzes 44 classes with executable instructions; the source tree also contains interfaces without executable counters (56 Java source types total).

| Package | Instruction Coverage | Branch Coverage | Line Coverage |
|---|---:|---:|---:|
| `service.domain.impl` | 402 / 407 (**98.8%**) | 18 / 18 (**100.0%**) | 97 / 97 (**100.0%**) |
| `service.application.impl` | 254 / 254 (**100.0%**) | n/a | 74 / 74 (**100.0%**) |
| `web.controllers` | 219 / 219 (**100.0%**) | n/a | 71 / 71 (**100.0%**) |
| `web.exception` | 38 / 38 (**100.0%**) | n/a | 10 / 10 (**100.0%**) |
| `web.filters` (`JwtFilter`) | 100 / 125 (**80.0%**) | 10 / 18 (**55.6%**) | 30 / 34 (**88.2%**) |
| `helpers` (`JwtHelper`) | 90 / 90 (**100.0%**) | n/a | 25 / 25 (**100.0%**) |
| `config.security` | 219 / 219 (**100.0%**) | n/a | 38 / 38 (**100.0%**) |
| `dto.domain` & `dto.security` | 289 / 289 (**100.0%**) | n/a | 52 / 52 (**100.0%**) |
| `model.domain` | 140 / 152 (**92.1%**) | n/a | 50 / 54 (**92.6%**) |
| `model.exceptions` & `model.enums` | 108 / 108 (**100.0%**) | n/a | 23 / 23 (**100.0%**) |
| `config.initialization` (`DataInitializer`, `@Profile("!test")`) | 0 / 447 (**0.0%**) | n/a | 0 / 43 (**0.0%**) |
| `config.openapi` | 30 / 30 (**100.0%**) | n/a | 8 / 8 (**100.0%**) |
| `constants` | 4 / 7 (**57.1%**) | n/a | 1 / 2 (**50.0%**) |
| Application bootstrap (base package) | 8 / 13 (**61.5%**) | n/a | 2 / 4 (**50.0%**) |
| **Total (all 44 executable classes)** | 1901 / 2398 (**79.3%**) | 28 / 36 (**77.8%**) | 481 / 535 (**89.9%**) |
| **Total (excluding DataInitializer)** | 1901 / 1951 (**97.4%**) | 28 / 36 (**77.8%**) | 481 / 492 (**97.8%**) |

`DataInitializer` is disabled under the `test` profile, so seed startup behavior is not exercised by this suite. Report both totals rather than hiding that exclusion.

`OrderServiceImpl` has 100% line (33/33) and branch (10/10) coverage but misses five instructions. The XML attributes those instructions to the unexecuted `UserNotFoundException` supplier in `findOrCreatePending` (`lambda$findOrCreatePending$1`). Executing a source line does not imply every instruction on that line executed.

100% domain-service branch coverage is specific to the branches JaCoCo counts. It does not establish all inputs, concurrency safety, complete assertions, or 100% whole-application coverage. Application services have no counted JaCoCo branches (`n/a`), so their 100% instruction/line values are reported separately.

## 4. Scenario Assessment and Defect Evidence

The 50 designs in [TestCases.md](./TestCases.md) have the following **scenario assessments**, separate from the 111 automated execution results:

| Assessment | Count | Meaning |
|---|---:|---|
| Pass | 35 | Available test/source evidence supports the scenario; not every listed acceptance detail has a dedicated assertion |
| Fail | 13 | Current behavior conflicts with the intended acceptance criterion |
| Partial | 1 | TC-32: stock-1 add succeeds, but second add has defective error mapping |
| Design review | 1 | TC-35: duplicate dish entries are characterized; a merged line is not an established SRS requirement |
| **Total** | **50** | |

The 13 Fail rows and TC-32 reference **four defects**: DEF-02, DEF-08, DEF-09 and DEF-10. TC-35 records the separate DEF-07 design observation. The defect register contains **11 open findings** overall (0 High, 7 Medium, 4 Low); this is not a claim that all 12 were reproduced by black-box tests.

- **TC-06:** Unknown-user login returns 403. It now consistently fails the intended 401 contract (DEF-09), matching the SRS and defect register. Its automated characterization still passes.
- **48 of 50 designs have a related API test method**, with exact names in TestCases Section 4. TC-15 has source evidence only; TC-38 has unit/source evidence, not a direct API test.
- API tests for unhandled domain errors assert `ServletException` and its root cause; they do not assert a rendered HTTP 500 response from a live server. A deployed server would normally map an unhandled exception to 500.
- TC-39's API evidence covers creating a pending order; unit tests cover reuse/create branches. No repeated HTTP-lookup assertion or concurrent uniqueness check is claimed.
- DEF-01 has passing regression tests. DEF-02/08/09/10 have automated characterization for the named paths. DEF-07 has a representation characterization. DEF-03/04/05/06/11/12 are source-inspection findings; no exploit, performance or recursion execution is claimed.

## 5. Requirements Not Fully Verified

| Requirement / area | Evidence and limit |
|---|---|
| FR-24 / NFR-09 startup seeding | Four users, ten restaurants, twenty dishes and the profile guard inspected in DataInitializer; disabled during the suite; no new runtime seed acceptance run |
| NFR-01 response time | ~500 ms target retained; no latency benchmark or defined workload/percentile result |
| NFR-02 / NFR-06 concurrent integrity | Sequential stock tests and transaction annotations inspected; no concurrent request/locking test or uniqueness proof |
| NFR-03 / NFR-04 security | Selected JWT failures, role denials and OWNER inheritance covered; no exhaustive endpoint-by-role matrix or attack campaign |
| NFR-05 validation | Missing-password API characterization; empty-name inspection; no complete field/boundary/email matrix |
| NFR-06 stock integrity | Positive/zero/one stock, absent-order membership and cancellation restoration per repeated dish occurrence are tested; DEF-01 regression passes |
| NFR-07 order integrity | Non-empty/empty/no-pending-order transitions tested; no immutable post-finalization invariant or referenced-deletion policy established |
| NFR-08 errors | JWT error JSON tested; domain exception mapping remains defective |
| NFR-10 / NFR-11 architecture/persistence | Layering inspected and H2 integration exercised; no database migration/production portability test |
| NFR-12 runtime | Suite verified with Java 21; other JVM versions not certified |
| NFR-13 CORS | Exact hard-coded origin inspected; no dedicated browser CORS campaign |
| Cancellation stock restoration | TC-43 and UT-39 verify restoration per order entry, including repeated occurrences of the same dish. No concurrency test is claimed. |
| Referenced deletion | The policy for deleting a restaurant with dishes, or a dish referenced by orders, remains unspecified and is not directly tested. |

## 6. Verdict Against Exit Criteria

| Exit Criterion ([TestPlan.md](./TestPlan.md)) | Target | Actual | Met? |
|---|---|---|---|
| Implemented unit/API tests execute without failures/errors | 111 executed, none skipped | 111 passed; 0 failures/errors/skips | **Yes** |
| Domain-service branch coverage | >=80% | 100.0% (18/18) | **Yes** |
| Critical scenarios have documented acceptance evidence and gaps | Evidence and outcomes explicit | Mapped tests and inspection; gaps and failed requirements remain visible | **Documented; not full acceptance** |
| **Release gate:** no open High defect without waiver | 0 open High or a documented waiver | DEF-01 closed after unit and API verification. Medium: DEF-02, DEF-03, DEF-06, DEF-08, DEF-09, DEF-10, DEF-11 (7) | **Yes** |

- **Test Execution Verdict: PASS** — 111/111 implemented tests pass, with zero skipped tests.
- **Release Readiness Verdict: CONDITIONAL FAIL / NOT READY FOR PRODUCTION** — 13 scenarios fail and dedicated acceptance gaps are documented. Passing characterization tests do not waive these defects.

## 7. Recommendations

1. Keep TC-37 and UT-30 in the regression suite. Verify mixed-item orders and concurrent updates separately.
2. Fix DEF-08: correct restaurant security matcher order; review mutation method security (DEF-12).
3. Fix DEF-02/DEF-09: add structured domain-error mapping (400/401/404/409) and a 401 authentication entry point.
4. Fix DEF-10: add explicit DTO validation consistent with NFR-05; allow zero stock but reject negative stock.
5. Address DEF-06/DEF-11: externalize the JWT secret/shorten token lifetime and prevent Lombok recursion on entity relationships.
6. Add missing acceptance evidence only when undertaking that test work: TC-15/TC-38 API paths, runtime seeding, complete validation/authorization matrices, response time and concurrent stock/pending-order integrity.
7. Define referenced-deletion behavior and keep the order-line model improvement DEF-07 separate from established requirements. After application fixes, revise characterization assertions to the intended behavior and regenerate this report.

## Shared classroom demo

23 December 2026. The standard suite passed 121 tests, the separate Lab1EvidenceIT suite passed 5 and Vitest passed 13. The 139 automated tests overlap with the 12 multi-user scenarios. The earlier 111, 112 and 128 counts refer to dated baselines.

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

| Defect | Case | Severity | Initial result | Fix and retest | Status |
| --- | --- | --- | --- | --- | --- |
| DEF-14 | MU-09 | High | After restart the role reader rejected the persisted value Role.2. The first sign-in failed. | Map role and order status explicitly to VARCHAR. The seeded login worked on the next run. | Passed on fresh DB |
| DEF-15 | MU-09 | High | Register, stop the server immediately, then sign in after restart. Expected 200, got 401. | Set H2 WRITE_DELAY=0. Repeat with a new account and the same data directory. Login returned 200 and stock stayed at 7. | Passed on fresh DB |

[Multi-user evidence and limitations](MultiUser/README.md)
