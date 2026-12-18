# Food delivery web app

The React client uses the Spring Boot API for the catalog, pending orders, account management and role-specific screens. See the [project setup](../README.md) to run both services.

Run these commands from this directory after installing dependencies with `npm ci`.

| Command | Purpose |
|---|---|
| `npm run dev` | Serve the app on port 3000 |
| `npm test` | Run Vitest with Testing Library and jsdom |
| `npm run lint` | Check React and TypeScript with Oxlint |
| `npm run build` | Type-check and build the production assets in `dist` |

Set `VITE_API_BASE_URL` before starting Vite to change the default API origin of `http://localhost:8080`. Use the origin without the `/api` suffix.

The frontend tests mock HTTP responses. They cover the displayed order and retry behavior. To verify saved stock, run the backend tests in [OrderApiTest](../food-delivery-backend/src/test/java/mk/ukim/finki/fooddeliverybackend/api/OrderApiTest.java).
