# Food delivery web app

The React client uses the Spring Boot API for the catalog, pending orders, account management and role-specific screens. See the [project setup](../README.md) to run both services.

Run these commands from this directory after installing dependencies with `npm ci`.

| Command | Purpose |
|---|---|
| `npm run dev` | Serve the app on port 3000 |
| `npm run test:orders` | Run the Edge browser checks against a fresh local API. See below. |
| `npm test` | Run Vitest with Testing Library and jsdom |
| `npm run lint` | Check React and TypeScript with Oxlint |
| `npm run build` | Type-check and build the production assets in `dist` |

Set `VITE_API_BASE_URL` before starting Vite to change the default API origin of `http://localhost:8080`. Use the origin without the `/api` suffix.

The Vitest component tests mock HTTP responses. They cover the displayed order and retry behavior. To verify saved stock, run the backend tests in [OrderApiTest](../food-delivery-backend/src/test/java/mk/ukim/finki/fooddeliverybackend/api/OrderApiTest.java).

## Order checks in Microsoft Edge

Use a fresh, disposable H2 demo instance. This check creates a test customer, adds dishes and cancels an order. It expects the seeded customer to start with no pending order. Keep port 3000 free. The test starts its own preview and ignores local API overrides.

1. From food-delivery-backend, run `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=18127 --server.address=127.0.0.1"` with Java 21. Wait for startup.
2. From food-delivery-frontend with dependencies installed and Edge available, run `npm run test:orders`. Optionally set `$env:ORDER_SCREENSHOTS = "$PWD\dist\checks"` in PowerShell to retain screenshots.
3. Stop the disposable backend after the run. Restart it before repeating the first-load test.

The test coordinates four browser contexts, checks the same item after reload, measures table overflow at four widths and checks stock after repeated removal and cancellation. It also tests invalid and corrected registration email. Browser observations complement the database row-count assertion in OrderApiTest.
