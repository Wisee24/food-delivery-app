# Food Delivery Spring Boot Application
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
  - `SRS.md` — Software Requirements Specification + Mermaid UML diagrams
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

The application starts on `http://localhost:8080` with an in-memory H2 database seeded with demo data (3 users: `customer`, `owner`, `admin`; 10 restaurants; 20 dishes). No external database setup is required.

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
