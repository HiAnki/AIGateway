# AI Gateway

A Spring Boot service that puts **one API in front of several LLM providers**. Your apps call the gateway with a gateway-issued API key, and the gateway picks the right provider for the requested model, calls it with the real provider key, and returns a single, consistent response format.

Supported providers today: **Google Gemini** and **Groq**.

## Why use it

- **One API, many models**: apps send `model` + `inputMessage`; they don't need provider SDKs or provider keys.
- **Provider keys stay on the server**: each app gets its own gateway key, which an admin can create, expire, or delete without touching the provider accounts.
- **Resilience built in**: rate-limit (429), server-error (5xx) and connection failures are retried, then the request falls back to another provider.
- **Consistent errors**: every error comes back as `{"message": "...", "statusCode": ...}` with a matching HTTP status.

## How a request flows

```mermaid
flowchart LR
    App -->|Bearer gw_... key| Auth[Auth check<br/>hash key, look up in MySQL]
    Auth --> Router[Pick provider<br/>from model name]
    Router --> Gemini[Gemini adapter]
    Router --> Groq[Groq adapter]
    Gemini -. 429 / 5xx / timeout:<br/>retry, then fall back .-> Groq
```

## Quick start (Docker, recommended)

**Requirements:** Docker with Docker Compose, a Gemini API key, a Groq API key.

1. **Clone the repo**

   ```bash
   git clone <this-repo-url>
   cd ai-gateway
   ```

2. **Create a `.env` file** in the project root:

   ```properties
   GEMINI_API_KEY=your-gemini-key
   GROQ_API_KEY=your-groq-key
   GATEWAY_MASTER_KEY=gw_master_key_replace-with-a-random-value

   db_url=jdbc:mysql://localhost:3307/ai_gateway
   db_user=root
   db_password=root
   ```

   Generate a random master key with:

   ```bash
   echo "gw_master_key_$(openssl rand -base64 32 | tr '+/' '-_' | tr -d '=')"
   ```

   `.env` is git-ignored, so your keys never get committed. `db_user`/`db_password` must match the MySQL credentials in `docker-compose.yml` (`root`/`root` by default).

3. **Start MySQL and the gateway**

   ```bash
   docker compose up --build
   ```

   The gateway runs on **http://localhost:8080**. Check it's up:

   ```bash
   curl http://localhost:8080/actuator/health
   # {"status":"UP"}
   ```

Data is kept in the `ai-gateway-data` Docker volume, so API keys survive restarts. `docker compose down -v` deletes it.

## Run locally without Docker for the app

Useful while developing, so you can restart the app quickly or debug it from your IDE.

**Requirements:** Java 21, plus MySQL (the Docker one is easiest).

```bash
docker compose up -d mysql     # MySQL only, on localhost:3307
./mvnw spring-boot:run         # reads .env from the project root
```

The `db_url` in the `.env` above already points at `localhost:3307`. When the app runs inside Docker Compose, the compose file overrides it to reach the `mysql` container instead.

## Using the API

All endpoints live under `/ai-gateway`. Authenticate with an `Authorization: Bearer <key>` header.

### 1. Create an app key (admin)

Uses the **master key**.

```bash
curl -X POST http://localhost:8080/ai-gateway/api-keys \
  -H "Authorization: Bearer $GATEWAY_MASTER_KEY" \
  -H "Content-Type: application/json" \
  -d '{"appName": "my-app", "expiryDuration": 86400}'
```

```json
{
  "apiKey": "gw_3kQ9...",
  "message": "Copy this API key now. It will not be shown again."
}
```

| Field | Required | Description |
|---|---|---|
| `appName` | yes | Name of the app that will use the key |
| `expiryDuration` | no | Lifetime in **seconds**. Leave it out for a key that never expires |

The gateway stores only a SHA-256 hash of the key, so **save it now**: it can't be retrieved later.

### 2. Chat

Uses an **app key**.

```bash
curl -X POST http://localhost:8080/ai-gateway/chat \
  -H "Authorization: Bearer gw_3kQ9..." \
  -H "Content-Type: application/json" \
  -d '{"model": "openai/gpt-oss-20b", "inputMessage": "Explain HTTP in one sentence."}'
```

```json
{
  "outputMessage": "HTTP is the protocol browsers and servers use to ...",
  "model": "openai/gpt-oss-20b"
}
```

| Field | Required | Description |
|---|---|---|
| `inputMessage` | yes | The prompt; must not be blank |
| `model` | no | Defaults to `gemini-3.5-flash-lite` |

Check `model` in the response: if the requested provider was down, the gateway may have **fallen back** to another provider's model.

### 3. Delete an app key (admin)

Uses the **master key**; pass the app key you want to delete in the URL.

```bash
curl -X DELETE http://localhost:8080/ai-gateway/api-keys/gw_3kQ9... \
  -H "Authorization: Bearer $GATEWAY_MASTER_KEY"
# 204 No Content
```

## Supported models

| Provider | Models |
|---|---|
| Groq | `openai/gpt-oss-20b` |
| Gemini | `gemini-3.5-flash-lite` (default), `gemini-3.6-flash`, `gemini-3.8-flash`, `gemini-2.5-pro`, `gemini-2.5-flash`, … |

The full list is in [`Constants.java`](src/main/java/com/example/ai_gateway/util/Constants.java). The gateway returns text only, so image, speech and music models in that list won't give useful output yet.

### Test models

When the app is **not** running with the `prod` profile, two fake models let you test error handling without calling a real provider:

| Model | Behaviour |
|---|---|
| `dummy-fail` | Fails immediately with a 500 |
| `dummy-crash` | Simulates a provider outage: retried 3 times, then falls back to the real default models |

## Errors

Every error uses the same shape:

```json
{ "message": "inputMessage must not be blank", "statusCode": 400 }
```

| Status | When |
|---|---|
| 400 | Invalid input, malformed JSON, or unsupported model |
| 401 | Missing, invalid, or expired key |
| 404 / 405 | Unknown URL / wrong HTTP method |
| 500 | All providers failed after retries and fallback (`"No provider available"`), a provider rejected the request (e.g. bad provider key), or an unexpected gateway error |

## Configuration reference

| Variable | Description |
|---|---|
| `GEMINI_API_KEY` | Google Gemini API key |
| `GROQ_API_KEY` | Groq API key |
| `GATEWAY_MASTER_KEY` | Admin key for managing app keys. The app **won't start** if it's empty |
| `db_url` | JDBC URL of the MySQL database |
| `db_user` / `db_password` | MySQL credentials |

## Project layout

```
src/main/java/com/example/ai_gateway/
├── controller/   REST endpoints (chat, api-keys)
├── service/      chat routing + fallback, API key management
├── provider/     one adapter per LLM provider, plus the factory that picks one
├── client/       HTTP clients for Gemini and Groq, shared request/error handling
├── security/     auth interceptor and the @AdminOnly / @AppKeyRequired annotations
├── domains/      JPA entities (ApiKey)
├── repository/   database access
├── exception/    custom exceptions and the global error handler
└── dto/          request/response records
```

**Adding a provider**: implement `providerAdapter`, annotate it with `@Component`, and add its models to `Constants`; the factory picks it up automatically.

## Tech stack

Java 21 · Spring Boot 4 · Spring Data JPA · MySQL 8 · Docker Compose
