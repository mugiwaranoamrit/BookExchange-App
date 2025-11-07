# BookExchange - Microservices Book‑Swap Web App​

BookExchange is a microservices web application for peer‑to‑peer book swapping that reduces negotiation friction with a 1-4 value scale, integrates real‑time trade‑scoped chat, and secures access via Keycloak OIDC, with a React + TypeScript SPA as the client.​

## Key features:
- Searchable catalogue of user‑listed books with details and images.​

- Structured trade workflow: propose, counter, accept/decline, cancel with server‑guarded state transitions.​

- Value‑balance invariant on a 1-4 scale to keep offers fair and cut haggling.​

- Real‑time messaging per trade using WebSocket/STOMP with persist‑before‑broadcast.​

- Admin panel to moderate users and listings with enforced RBAC.​

- OCR backend endpoint for title/author/ISBN suggestions, intentionally UI‑gated pending accuracy hardening.​

## Architecture:
- Spring Cloud API Gateway fronting domain services with JWT validation and relay, plus Config Server and Eureka Service Registry.​

- Four domain services with database‑per‑service: User, Book, Trade, Messaging.​

- React + TypeScript SPA (Vite, React Router, React Query) as the only client of the gateway.​

- STOMP destinations: send to /app/trade/{id}/send, subscribe to /topic/trade/{id} with SockJS fallback.​

- Explicit error contracts and correlation IDs for traceability and testability.​

## Tech stack:
- Backend: Java 21, Spring Boot, Spring Cloud Gateway, Eureka, Bean Validation, JPA/JDBC.​

- Identity/Security: Keycloak OIDC, JWT, route protection at gateway, role checks in services.​

- Frontend: React 18, TypeScript, Vite, React Router, React Query, Axios.​

- Messaging: WebSocket/STOMP with persist‑before‑broadcast for at‑least‑once on reconnect.​

- Data: MySQL 8 per service with optimistic locking where needed.​

## Domain and API overview:
- Core entities: User, Book, Trade, TradeItem, Thread, Message with service‑owned schemas and indexes for frequent access paths.​

- Representative REST routes through the gateway: /api/users/me, /api/books, /api/trades, /api/trades/{id}/offer, /api/trades/{id}/accept, admin routes under /api/admin.​

- Pagination and filtering conventions for collections: page, size, sort, and q for keyword search.​

- Normalised error envelope with codes, messages, and correlationId.​

## Trade workflow:
- States: OPEN → COUNTER → {ACCEPTED, DECLINED} with CANCELLED allowed pre‑acceptance.​

- Invariant: offers must balance on submission across the 1-4 scale; violations return 400/422 with clear guidance.​

## Getting started​:
### Prerequisites:
- Java 21 (JDK) and Maven 3.9+, Node.js 18+ and npm, MySQL 8.x, Keycloak (local or container), Git, and a modern browser.​

### Repository layout (illustrative):
- backend/: config‑server, service‑registry (Eureka), api‑gateway, user‑service, book‑service, trade‑service, messaging‑service.​

- webapp/: React + Vite + TypeScript SPA.​

### Environment configuration:
- SPA .env example: VITE_API_BASE, VITE_OIDC_URL, VITE_OIDC_CLIENT_ID.​

- Gateway/services: KEYCLOAK_URL/REALM/CLIENT_ID, ALLOWED_ORIGINS, per‑service DB_URL_/DB_USER_/DB_PASS_*, and EUREKA_URL.​

### Example SPA env:
```
VITE_API_BASE=http://localhost:8080
VITE_OIDC_URL=http://localhost:8081/realms/bookexchange
VITE_OIDC_CLIENT_ID=webapp-spa
```
- The variables above match Appendix A and should be set per local environment.​

### Keycloak setup (example):
- Create realm bookexchange, public client webapp‑spa with SPA origin redirect URIs, roles USER and ADMIN, and seed users U1/U2 with roles.​

### Database setup (MySQL 8):
- Create per‑service schemas: usersvc, booksvc, tradesvc, messagesvc and set per-service credentials if desired.​

### Example:
```
mysql -u root -p -e "CREATE DATABASE usersvc; \
CREATE DATABASE booksvc; \
CREATE DATABASE tradesvc; \
CREATE DATABASE messagesvc;"
```
- This mirrors the database‑per‑service pattern described in the dissertation.​

### Build and run (local)​:
1) Build all services
From backend/:
```
mvn -q -DskipTests clean package
```
- This produces runnable jars for the config server, registry, gateway, and domain services.​

2) Start services in order
From backend/:
```
java -jar config-server/target/config-server.jar
java -jar service-registry/target/service-registry.jar
java -jar api-gateway/target/api-gateway.jar
java -jar user-service/target/user-service.jar
java -jar book-service/target/book-service.jar
java -jar trade-service/target/trade-service.jar
java -jar messaging-service/target/messaging-service.jar
```
- Start‑up order ensures config and discovery are available before services register and the SPA connects.​

3) Run the SPA
From webapp/:
```
npm install
npm run dev
# or build & preview
npm run build && npm run preview
```
- Use the SPA origin in ALLOWED_ORIGINS and ensure the gateway exposes /ws for STOMP.​

## Smoke tests (happy path)​:
- Browser: sign in as User1, add a book; sign in as User2 in another profile, search/browse, start trade, compose a balanced offer with the 1–4 scale, exchange messages, and accept to complete.​

- API spot checks: resolve profile via GET /api/users/me with a valid Bearer token, search via GET /api/books?q=term through the gateway.​

Example:
```
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/users/me
curl -H "Authorization: Bearer $TOKEN" "http://localhost:8080/api/books?q=term"
```
- These calls verify JWT relay at the gateway and representative collection filtering.​

## Troubleshooting​:
- 401/403 on REST: check token validity, realm/client IDs, and gateway JWT validation settings.​

- CORS/WebSocket blocked: include SPA origin in ALLOWED_ORIGINS and route /ws via the gateway.​

- Discovery failures: ensure Eureka is running and clients point to the correct EUREKA_URL.​

- DB errors: confirm schemas exist and per‑service credentials match configured URLs.​

- Chat not updating: verify STOMP/SockJS paths and that subscriptions are scoped to /topic/trade/{id}.​

## Security, privacy, and scope notes​:
- OAuth2/OIDC with JWT at the gateway, role‑based checks in services, and trade‑scoped WS subscriptions enforce boundaries.​

- No real personal data are required; the prototype was evaluated with seeded accounts and dummy listings, following low‑risk ethics guidelines.​

- OCR exists server-side and remains UI‑gated until precision/recall is adequate for end‑users.​

## Roadmap (extension points)​:
- Ratings service consuming TradeAccepted events to add trust signals.​

- Notification service for email/web notices on trade lifecycle events.​

- OCR hardening and a safe “Review suggested fields” UI step before activation by default.​

- Operational hardening: external broker for messaging, rate limiting, health/readiness probes, and basic dashboards.​
