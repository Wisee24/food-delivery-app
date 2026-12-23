# Lab 3 — Automation Testing

> **Backend baseline, 18 December 2026.** The subsequent [browser run](./Lab4_Browser_Evidence.pdf) added DEF-13 (High, open). The current [system log](./Lab4_System_Test_Defect_Log.xlsx) and [unit log](./Lab4_Unit_Test_Defect_Log.xlsx) contain 13 entries in total, 12 open. The separate 12 UI designs have 11 Pass and 1 Partial.

**Food Delivery App Backend · Group 8**

Document prepared: 18 December 2026. Execution baseline: 18 December 2026. Preparing this document does not constitute a new test run.

## 1. Purpose and relationship to the other labs

Lab 3 implements executable automated checks for the food-delivery backend. Both the isolated unit tests and the API integration tests are automated: the test code prepares inputs, invokes the application and checks assertions. Starting a test manually with an IDE or Maven does not make its checks manual.

| Lab | Deliverable | Relationship to Lab 3 |
|---|---|---|
| Lab 1 | 50 black-box designs in TestCases.md and Lab1_BlackBoxTestCases.xlsx | Describes preconditions, requests, intended results and observed behavior. Exact evidence mappings appear in TestCases Section 4 and the workbook's Traceability sheet. |
| Lab 2 | 56 unit designs in UnitTestCases.md and Lab2_UnitTestCases.xlsx | Describes the class-level objectives, inputs and assertions implemented in the six unit-test classes. |
| Lab 3 | 56 unit methods and 55 API integration methods | Provides executable checks and produces Maven Surefire and JaCoCo evidence. |
| Lab 4 | TestReport.md and DefectList.md | Interprets execution results, requirement assessments, open findings and release readiness. |

The 50 black-box designs and 111 automated methods count different artifacts. They must not be added together. A black-box perspective describes testing through inputs and outputs; unit/API describes the scope; automated/manual describes how checks are performed. An API test can automate a black-box scenario.

## 2. Tools, environment and test organization

| Component | Use in this project |
|---|---|
| Java 21 / Spring Boot 3.3.3 | Application runtime and framework. Recorded verification used Eclipse Adoptium JDK 21.0.8. |
| Maven Wrapper / Maven 3.9.9 | Resolves dependencies, compiles and runs the suite. |
| JUnit 5 | Discovers and executes methods annotated with @Test. |
| Mockito | Creates controlled collaborators for service unit tests and verifies selected interactions. |
| AssertJ / JUnit assertions / MockMvc matchers | Check objects, exceptions, HTTP responses and JSON fields. |
| Spring Boot Test / Spring Security Test / MockMvc | Loads the application context and exercises web handling and selected security paths in-process. |
| H2 in-memory database | Supplies real persistence for API integration fixtures. |
| JaCoCo 0.8.12 | Collects instruction, branch and line execution counters. |
| Maven Surefire | Writes per-class execution results to target/surefire-reports. |

All Java test classes are under the backend's test source tree:

```text
food-delivery-backend/
  src/test/java/mk/ukim/finki/fooddeliverybackend/
    unit/   6 classes, 56 tests
    api/    3 classes, 55 tests
  src/main/resources/application-test.properties
  target/surefire-reports/    generated execution results
  target/site/jacoco/         generated coverage report
```

The service unit classes use MockitoExtension, mocked dependencies and @InjectMocks. Domain tests mock repositories and, where relevant, PasswordEncoder. Dish application-service tests mock domain services. JwtHelperTest constructs its helper directly. None of these unit classes starts Spring or a database.

API classes use @SpringBootTest, @AutoConfigureMockMvc and @ActiveProfiles("test"). Their @BeforeEach setup cleans relevant repositories and creates independent fixtures. Generated entity IDs are used rather than relying on demo seed IDs. DataInitializer is annotated @Profile("!test"), so runtime seeding is disabled during the suite.

MockMvc dispatches requests inside the test process; these tests do not require a separately running backend or frontend and do not automate browser clicks. Selected tests send JWTs, including tokens generated directly during setup. Cases using @WithMockUser simulate an authenticated user and do not exercise JWT parsing. Direct token generation does not test the login screen.

## 3. Automated test inventory

| Level / source file | Tests | Main focus |
|---|---:|---|
| [unit/UserServiceImplTest.java](../src/test/java/mk/ukim/finki/fooddeliverybackend/unit/UserServiceImplTest.java) | 9 | Registration, credential handling, lookups and UserDetailsService behavior |
| [unit/RestaurantServiceImplTest.java](../src/test/java/mk/ukim/finki/fooddeliverybackend/unit/RestaurantServiceImplTest.java) | 8 | CRUD delegation and present/missing record paths |
| [unit/DishServiceImplTest.java](../src/test/java/mk/ukim/finki/fooddeliverybackend/unit/DishServiceImplTest.java) | 13 | CRUD, normal/zero/one stock and absent-item removal regression |
| [unit/OrderServiceImplTest.java](../src/test/java/mk/ukim/finki/fooddeliverybackend/unit/OrderServiceImplTest.java) | 13 | Pending-order reuse/creation and non-empty/empty/missing finalization |
| [unit/DishApplicationServiceImplTest.java](../src/test/java/mk/ukim/finki/fooddeliverybackend/unit/DishApplicationServiceImplTest.java) | 10 | DTO mapping, service coordination and missing related records |
| [unit/JwtHelperTest.java](../src/test/java/mk/ukim/finki/fooddeliverybackend/unit/JwtHelperTest.java) | 3 | Token generation/extraction and wrong-key/malformed token rejection |
| [api/UserApiTest.java](../src/test/java/mk/ukim/finki/fooddeliverybackend/api/UserApiTest.java) | 14 | Registration/login, profile/admin lookup and selected JWT/security failures |
| [api/RestaurantDishApiTest.java](../src/test/java/mk/ukim/finki/fooddeliverybackend/api/RestaurantDishApiTest.java) | 25 | Catalog CRUD, role restrictions and restaurant authorization characterization |
| [api/OrderApiTest.java](../src/test/java/mk/ukim/finki/fooddeliverybackend/api/OrderApiTest.java) | 16 | Pending orders, stock, finalization, role inheritance and defect characterizations |
| **Unit subtotal** | **56** | **Six classes** |
| **API subtotal** | **55** | **Three classes** |
| **Total** | **111** | **Nine classes** |

The counts above are implemented test methods, checked against the nine existing Surefire XML reports. There are no failures, errors or skipped methods in that recorded result. The four domain services have separate unit suites; other application-service paths are also exercised through the API integration tests, without claiming separate unit suites for all application services.

## 4. Implementation examples

### 4.1 Normal unit test — adding an in-stock dish

**File:** unit/DishServiceImplTest.java. **Method:** addToOrder_whenInStock_decreasesQuantityAndSavesBoth. **Trace:** FR-19 → TC-31 → UT-26.

```java
Dish dish = new Dish("Pizza", "Cheese", 10.0, 5, null);
Order order = new Order(user());
when(dishRepository.save(dish)).thenReturn(dish);
when(orderRepository.save(order)).thenReturn(order);

Order result = dishService.addToOrder(dish, order);

assertThat(dish.getQuantity()).isEqualTo(4);
assertThat(order.getDishes()).containsExactly(dish);
assertThat(result).isSameAs(order);
verify(dishRepository).save(dish);
verify(orderRepository).save(order);
```

Arrange creates stock five, an empty order and controlled repository responses. Act calls the real domain service once. Assert checks stock four, order membership and the returned object. The verify calls check that persistence was requested for both entities. Repository saves are mocked, so this test does not prove a database write.

### 4.2 API integration test — the same operation through web handling

**File:** api/OrderApiTest.java. **Method:** addDishToOrderReturns200AndDecrementsQuantity. **Design:** TC-31.

OrderApiTest.setUp creates a customer, a restaurant, a dish with stock five and an out-of-stock dish, then generates a customer JWT. The following excerpt is the implemented test body:

```java
mockMvc.perform(post("/api/dishes/" + dish.getId() + "/add-to-order")
                .header("Authorization", bearer()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("PENDING"))
        .andExpect(jsonPath("$.dishes", hasSize(1)))
        .andExpect(jsonPath("$.dishes[0].name").value("Pizza"));
assertThat(dishRepository.findById(dish.getId()).get().getQuantity()).isEqualTo(4);
```

This sends a POST through MockMvc, verifies HTTP 200, the PENDING status, one dish and its name, then reads the dish through the real repository to verify stored quantity four. That adds routing, security, DTO and persistence evidence to the unit example. It does not test the browser UI or every possible field and security combination.

### 4.3 Boundary and negative checks

UT-27 checks stock zero and verifies that addition raises DishOutOfStockException without requesting saves. UT-29 checks stock one and expects zero after a successful addition. The API method addDishWithQuantityOneSucceedsThenNextAddThrowsOutOfStock first verifies a successful stock-one addition, then checks the root cause of the exception on the next request.

The intended error contract and current behavior remain separate. TC-32 is assessed Partial because the first addition works but the next request's error mapping is defective. MockMvc tests for these unhandled errors assert ServletException and its domain root cause, rather than a rendered HTTP 500 response from a live server.

### 4.4 Regression test for removing an absent dish

FR-21 → TC-37 → UT-30 → DEF-01. The old code increased stock before checking membership. The corrected service returns the unchanged order when removal fails.

DishServiceImplTest.removeFromOrder_whenDishNotInOrder_leavesStockUnchanged_DEF01 — Stock stays at four and neither repository saves.

```java
Dish dish = new Dish("Pizza", "Cheese", 10.0, 4, null);
Order order = new Order(user());

Order result = dishService.removeFromOrder(dish, order);

verify(dishRepository, never()).save(any());
verify(orderRepository, never()).save(any());
assertThat(dish.getQuantity()).isEqualTo(4);
assertThat(result.getDishes()).isEmpty();
```

OrderApiTest.removeDishNotInOrderLeavesStockUnchanged_DEF01 — The API returns an empty order. Reloading the dish confirms stock is still five.

```java
mockMvc.perform(post("/api/dishes/" + dish.getId() + "/remove-from-order")
                .header("Authorization", bearer()))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.dishes", empty()));
assertThat(dishRepository.findById(dish.getId()).orElseThrow().getQuantity()).isEqualTo(5);
```

### 4.5 Cancellation with repeated dishes

FR-23 → TC-43 → UT-39. In OrderApiTest.cancelOrderWithDishesReturns200Canceled, the same dish is added twice. Stock falls from five to three. Canceling returns HTTP 200 with status CANCELED. A fresh repository lookup must show five again. Restoring only one unit per distinct dish would leave four and fail this test.

## 5. How to execute the automated tests

### 5.1 Prerequisites and the full suite

Open Food-Delivery-App-SpringBoot-master in IntelliJ or a terminal. Use Java 21. Dependencies must already be cached or Maven must have network access to resolve them. From the repository root in PowerShell:

```powershell
Set-Location .\food-delivery-backend
# Use the installed Java 21 path on the presentation machine.
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-21.0.8.9-hotspot'
.\mvnw.cmd -v
.\mvnw.cmd clean test
```

The recorded 18 December verification used `.\mvnw.cmd clean test` with Java 21 selected. This is the completed full-suite execution, not a claim that document generation reran the application tests.

### 5.2 Run one level or one selected method

From the backend folder, run unit tests only:

```powershell
.\mvnw.cmd "-Dtest=mk.ukim.finki.fooddeliverybackend.unit.*Test" test
```

Run API tests only:

```powershell
.\mvnw.cmd "-Dtest=mk.ukim.finki.fooddeliverybackend.api.*Test" test
```

Run the normal stock unit example:

```powershell
.\mvnw.cmd "-Dtest=DishServiceImplTest#addToOrder_whenInStock_decreasesQuantityAndSavesBoth" test
```

Run the DEF-01 unit regression:

```powershell
.\mvnw.cmd "-Dtest=DishServiceImplTest#removeFromOrder_whenDishNotInOrder_leavesStockUnchanged_DEF01" test
```

A selected run is not a fresh 111-test result. It can alter or leave stale files in target, and JaCoCo data may contain earlier executions. Use clean test before making fresh full-suite result or coverage claims. The documented domain-branch target of at least 80% is not enforced by a JaCoCo check goal in the current POM.

### 5.3 Show a test in IntelliJ

Use Ctrl+N to open DishServiceImplTest and Ctrl+F to find the exact method. Point out Arrange, Act and Assert, then click the green Run icon beside that method. Explain the input and expected result before showing the pass/fail result. For API integration evidence, open OrderApiTest and show its setup, request, response assertions and stored-quantity assertion.

## 6. Recorded results and evidence locations

The execution baseline below is the 18 December 2026 result recorded in TestReport.md and the generated reports. The XML counters were read after the full suite completed; document generation does not rerun application tests.

```text
Tests run: 111, Failures: 0, Errors: 0, Skipped: 0
```

| Scope | Instruction coverage | Branch coverage | Line coverage |
|---|---:|---:|---:|
| Domain services | 402 / 407 (98.8%) | 18 / 18 (100.0%) | 97 / 97 (100.0%) |
| Whole application | 1901 / 2398 (79.3%) | 28 / 36 (77.8%) | 481 / 535 (89.9%) |
| Excluding disabled DataInitializer | 1901 / 1951 (97.4%) | 28 / 36 (77.8%) | 481 / 492 (97.8%) |

DataInitializer is disabled in the test profile, explaining its unexecuted startup code. The five uncovered domain-service instructions belong to the unexecuted exception supplier in OrderServiceImpl.findOrCreatePending. A source line can be executed without every bytecode instruction on it running.

| Evidence | Location relative to food-delivery-backend | What it establishes |
|---|---|---|
| Test implementation | src/test/java/mk/ukim/finki/fooddeliverybackend/unit/ and api/ | Actual inputs, calls, assertions and mocked/real dependencies. |
| Per-class results | target/surefire-reports/TEST-*.xml and matching .txt files | Recorded tests run, failures, errors and skips for each class. |
| Coverage overview | target/site/jacoco/index.html | Navigable coverage by package and class. |
| Coverage counters | target/site/jacoco/jacoco.xml and jacoco.csv | Machine-readable instruction, branch and line counts. |
| Acceptance mapping | TestCases.md Section 4; Lab1 workbook Traceability sheet | Named evidence methods and explicit scenario limitations. |
| Interpretation | TestReport.md and DefectList.md | Requirement assessments, findings and release verdict. |

Generated target files describe their particular execution and may change after another run. Code and report excerpts are evidence of the stated assertions; they are not a substitute for inspecting a new run's actual output.

## 7. Traceability, limits and conclusion

| Design / requirement | Automated evidence | Important limit |
|---|---|---|
| FR-19 / TC-31 / UT-26 | Normal add unit method and addDishToOrderReturns200AndDecrementsQuantity | Unit saves are mocked; API test supplies selected response and stored-stock assertions. |
| FR-19–FR-20 / TC-32 / UT-29 | Stock-one unit test and addDishWithQuantityOneSucceedsThenNextAddThrowsOutOfStock | Successful first add; defective second-call error mapping remains documented. |
| FR-21 / TC-37 / UT-30 / DEF-01 | Absent-item removal unit and API regressions | Both stock checks pass. DEF-01 is closed. |
| FR-18 / TC-39 / UT-34–UT-35 | Pending-order creation API test and reuse/create unit tests | Does not prove repeated HTTP lookup or concurrency uniqueness. |
| TC-38 / UT-53 | Missing-dish application-service unit test and source inspection | No direct API assertion for this removal path. |
| FR-23 / TC-43 / UT-39 | Cancel API and unit tests restore one stock unit per dish occurrence, including duplicate entries | Sequential behavior is covered; concurrency is not. |

Forty-eight of the 50 black-box designs have a related API method; TC-15 and TC-38 have the narrower evidence noted above. A mapping does not establish every expected response field or postcondition. The full 50 assessments remain 35 Pass, 13 Fail, 1 Partial and 1 Design review, separate from automated execution totals.

Performance/load, concurrent stock integrity, full endpoint-role and validation matrices, runtime seed acceptance and browser UI automation are outside the evidence supplied by this suite. Cancellation of a non-empty pending order restores stock for every dish entry in the same transaction as its status change; concurrent stock integrity is still unverified. The policy for deleting referenced records remains unspecified. Transaction annotations alone do not prove concurrent safety.

**Execution verdict: PASS.** All 111 implemented methods passed in the recorded baseline. **Release readiness: CONDITIONAL FAIL / NOT READY FOR PRODUCTION.** DEF-01 is closed. Thirteen acceptance scenarios still fail. High coverage and passing characterizations do not waive those findings.

Lab 3 therefore provides repeatable automated checks and measurable evidence for the earlier designs. Its practical deliverables are the test source, run commands and generated results, accompanied by clear statements of what was and was not verified.

## References

- [Test Plan](./TestPlan.md), [Test Specification](./TestSpecification.md), [Black-Box Test Cases](./TestCases.md), [Unit Test Case Designs](./UnitTestCases.md).
- [Lab 1 workbook](./Lab1_BlackBoxTestCases.xlsx), [Lab 2 workbook](./Lab2_UnitTestCases.xlsx).
- [Test Report](./TestReport.md), [Defect List](./DefectList.md), [Mid-Term Progress Report](./MidTermReport.md).
- Source files and named test methods listed above; all Java paths in sections 3–4 are relative to src/test/java/mk/ukim/finki/fooddeliverybackend/.

## Shared classroom demo

Build the online demo using the source README. Run node e2e/multi.mjs from food-delivery-frontend. It starts isolated services on 18141 and 18142. It never targets the shared classroom database.

[Multi-user evidence and limitations](MultiUser/README.md)
