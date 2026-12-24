# Food Delivery Spring Boot Application

## Shared classroom demo · 23 December 2026

Use the shared profile for the multi-user presentation. The standard development profile described later still uses disposable data. See [the test evidence](food-delivery-backend/docs/MultiUser/README.md) and [the illustrated supplement](food-delivery-backend/docs/MultiUser/MultiUser.pdf).

### Run on Windows

1. Install JDK 21, set JAVA_HOME, and use Node.js 24 with npm. Use the Maven wrapper or Maven 3.9.9. For public access, install [cloudflared](https://developers.cloudflare.com/tunnel/downloads/) on PATH or put cloudflared.exe under %LOCALAPPDATA%\FoodDeliveryLab. The prepared presentation machine already has it.
2. Run Start-Demo.cmd from the source folder. The first build requires Internet access. Keep its terminal open. Use Start-Demo.cmd --local to skip the tunnel. For a rebuild after code changes, stop the demo, run mvnw.cmd package in food-delivery-backend and npm run build in food-delivery-frontend. Leave VITE_API_BASE_URL unset for the shared build.
3. Open %LOCALAPPDATA%\FoodDeliveryLab\Access.txt after startup. Share the temporary HTTPS link, room code and one assigned test login per participant. Keep the file itself private. Accounts are customer, customer2, owner and admin. Use separate devices or browser profiles. Tabs in one profile share local storage.
4. The guest page asks for a room code, then the app asks for the assigned login. Use synthetic records only. The owner can edit inventory. After another session changes stock, reload before making an edit. Reload the catalog to see changes made on another device.
5. Stop with Stop-Demo.cmd or Ctrl+C. The session expires after eight hours, or earlier if the laptop sleeps or loses its connection. Restart to get a new URL and code. Keep private.json and orders.mv.db together in the private directory. The account passwords persist between sessions.

### Reproduce the tests

The [23 December run](food-delivery-backend/docs/MultiUser/Run_2026-12-23/Verification.txt) passed 139 automated tests. All 12 MU scenarios also passed. Their coverage overlaps the automated suites.

Run Verify-Project.ps1 from PowerShell with Maven selected, then package the backend and build the frontend as above. From food-delivery-frontend, run node e2e/multi.mjs with Edge installed. The script uses isolated ports 18141 and 18142, creates a new temporary H2 file and writes results under food-delivery-backend/target/multi. The presentation ports are 18081 and 18082. The browser test deliberately drops a committed response and stops its own test server. It leaves the shared server alone.

### Demo limits

One Java process coordinates inventory updates. Do not run multiple replicas. The gateway binds to loopback and proxies the production UI and selected app API paths. Order-add requests from the shared UI carry an Idempotency-Key. Clients omitting the header use the original single-attempt behavior. Receipt history persists with the demo database. The room code protects access to test material. This setup is for a temporary classroom demonstration only.


## Spring Boot API, React client and testing project

This project is a RESTful API built with Java 21 and Spring Boot 3.3.3 for a food delivery platform, alongside a complete Software Testing & QA deliverables suite (SRS, Test Plan, Test Specification, Black-Box Test Cases, Unit Test Cases, JUnit 5 + Mockito & MockMvc tests, JaCoCo Coverage, Defect List, Test Report, and Mid-Term Report).

## Key Features

* **User Management & JWT Auth:** Registration (`ROLE_CUSTOMER`), login (JWT issuance), profile lookup (`/api/user/me`), and admin user lookup (`/api/user/{username}`), with `ADMIN -> OWNER -> CUSTOMER` role hierarchy.
* **Restaurant & Dish Catalog:** CRUD operations for restaurants and dishes, plus dish stock quantity tracking.
* **Order Processing:** Customer pending order workflow (`PENDING` -> `CONFIRMED` or `CANCELED`), adding/removing dishes with stock adjustments.
* **RESTful API:** JSON endpoints under `/api/*` with OpenAPI/Swagger documentation (`/swagger-ui/**`).
* **Data Persistence:** Managed by an **H2 in-memory database** (`jdbc:h2:mem:food-delivery`) via Spring Data JPA, seeded at startup with demo users, restaurants, and dishes.

## Project Structure
- `food-delivery-backend/src/main/java` — Spring Boot backend (Controllers, Application/Domain Services, Models, Security, Repositories)
- `food-delivery-backend/src/main/resources` — Application and test profile properties
- `food-delivery-backend/src/test/java` — JUnit 5 + Mockito unit tests (`unit/`) and MockMvc API integration tests (`api/`)
- `food-delivery-backend/docs` — Course deliverables:
  - `SRS.md` — [Vietnamese SRS V3.0](food-delivery-backend/docs/SRS.md) · 24 use cases, diagrams, browser screenshots and traceability tables
  - `TestPlan.md` — Test Plan (`TP-G8-FDB-2026-001`)
  - `TestSpecification.md` — Formal Test Specification (`TS-01`..`TS-11`) with evidence boundaries
  - `TestCases.md` — Black-Box System Test Cases
  - `UnitTestCases.md` — Unit Test Case Designs
  - `DefectList.md` — Defect Log
  - `TestReport.md` — Final Test Execution & JaCoCo Coverage Report
  - `MidTermReport.md` — Mid-Term Progress Report
  - [Document index](./food-delivery-backend/docs/README.md) — Word/PDF editions of the project documents

## Installation and Local Setup

### Prerequisites

* Java Development Kit (JDK) 21
* Maven (or included Maven Wrapper `mvnw` / `mvnw.cmd`)

### Running the backend

```bash
cd food-delivery-backend
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
Set-Location food-delivery-backend
.\mvnw.cmd spring-boot:run
```

The application starts on `http://localhost:8080` with an in-memory H2 database seeded with demo data (4 users: `customer`, `customer2`, `owner`, `admin`; 10 restaurants; 20 dishes). No external database setup is required.

### Running the web app

With the backend running, open a second PowerShell terminal at the repository root. Use Node.js and npm.

```powershell
Set-Location food-delivery-frontend
npm ci
npm run dev
```

Open [the web app](http://localhost:3000). The default API address is `http://localhost:8080`. Restarting the backend resets the in-memory demo data.

### Checking the order workflow

For the automated four-browser check, see [Edge setup](food-delivery-frontend/README.md#order-checks-in-microsoft-edge). The [19 December retest](food-delivery-backend/docs/Retest_2026-12-19.md) supplements the original lab counts.

1. Start with an empty order and a dish with at least two portions. Note its stock.
2. Add it twice. Verify the order shows two portions. Cancel and reload Dishes. Stock should return to its starting value.
3. Add one portion and open the same order in two tabs. Remove the item in the first tab, then click Remove in the second without refreshing it. Reload Dishes. Stock should equal the starting value again.

See [frontend checks](food-delivery-frontend/README.md) and [backend test results](food-delivery-backend/docs/TestReport.md) for the automated evidence and remaining gaps.

### Running the backend tests and coverage report

```powershell
Set-Location food-delivery-backend
.\mvnw.cmd clean test
```

This runs the full JUnit 5 + Mockito unit test suite and MockMvc API integration test suite, and generates a JaCoCo coverage report at `target/site/jacoco/index.html`.


## Verify the working copy on Windows

Run `./Verify-Project.ps1` in PowerShell from the repository root with JDK 21 selected in JAVA_HOME, Node.js, npm, Edge and free ports 3000 and 18127. For an existing local Maven installation use `./Verify-Project.ps1 -Maven "C:/path/to/mvn.cmd"`. Add `-Offline` to use cached Maven artifacts.

The script runs client lint, Vitest, a production build, the standard Maven suite and five separate live HTTP cases. It starts a disposable local API, runs the Playwright checks and stops that instance. Screenshots go to food-delivery-backend/target/order-checks. The standard Maven test lifecycle does not automatically run Lab1EvidenceIT.
