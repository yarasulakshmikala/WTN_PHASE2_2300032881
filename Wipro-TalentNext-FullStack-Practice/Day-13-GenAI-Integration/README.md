# Day 13: GenAI Integration with Spring Boot

`genai-integration-service` is a Java 21 REST backend that sends prompts to a configurable OpenAI-compatible chat completion API using Spring WebClient. It demonstrates prompt templates, request validation, safe externalized credentials, structured provider errors, and bounded in-memory chat history.

## Architecture

```mermaid
flowchart LR
    Client[Postman / REST client] --> API[Spring MVC REST API :8081]
    API --> Validate[Bean Validation]
    Validate --> Service[AI Service]
    Service --> Prompts[Prompt templates]
    Prompts --> ClientAdapter[AI provider client]
    ClientAdapter -->|HTTPS JSON + Bearer token| Provider[OpenAI-compatible API]
    Provider --> ClientAdapter
    ClientAdapter --> History[Bounded in-memory history]
    Service --> API
```

## Technology stack

- Java 21 and Maven Wrapper
- Spring Boot 3.4.5, Spring MVC, Spring WebClient
- Jackson JSON and Jakarta Bean Validation
- Springdoc OpenAPI / Swagger UI
- JUnit 5, Mockito, Spring Boot Test

Spring MVC serves synchronous REST endpoints. Spring WebClient makes the outbound chat-completion request; Reactor Netty provides the HTTP client connector and timeout handling.

## Folder structure

```text
Day-13-GenAI-Integration/
|-- pom.xml
|-- mvnw.cmd
|-- src/
|   |-- main/java/com/wipro/talentnext/genai/
|   |   |-- api/                 REST controller and global error handler
|   |   |-- config/              External AI properties and WebClient setup
|   |   |-- dto/                 Validated requests and response models
|   |   |-- provider/            OpenAI-compatible client and provider errors
|   |   `-- service/             Prompt templates, AI workflow, history
|   `-- test/java/               Controller, service, provider and startup tests
|-- postman/Day-13-GenAI-Integration.postman_collection.json
`-- README.md
```

## GenAI integration

The service sends `POST {AI_BASE_URL}/chat/completions` with a JSON body containing the configured model and `messages` array. The API key is sent only in the HTTP `Authorization: Bearer ...` header. The provider response is parsed from `choices[0].message.content`; malformed or empty response structures are returned as a clear upstream error.

Supported APIs:

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/ai/chat` | General AI chat |
| POST | `/api/ai/summarize` | Summarize submitted text |
| POST | `/api/ai/explain` | Explain a technical topic simply |
| GET | `/api/ai/health` | Application liveness |
| GET | `/api/ai/config-status` | Provider configuration availability, without secrets |
| GET | `/api/ai/history` | Up to 500 recent successful AI responses |
| DELETE | `/api/ai/history` | Clear this process's in-memory history (204 response) |

### Request and response examples

Chat:

```json
{
  "prompt": "Explain dependency injection in Spring with a short example.",
  "conversationId": "talentnext-demo"
}
```

Summarize:

```json
{
  "text": "Spring Boot configures application components based on classpath dependencies and application settings."
}
```

Explain:

```json
{
  "topic": "How a Java HashMap handles collisions"
}
```

Successful AI requests return HTTP 200:

```json
{
  "conversationId": "talentnext-demo",
  "prompt": "Explain dependency injection in Spring with a short example.",
  "response": "Dependency injection supplies an object with the dependencies it needs.",
  "model": "gpt-4o-mini",
  "timestamp": "2026-12-31T04:30:00Z"
}
```

The response `prompt` contains the user's original input, not the constructed system prompt. Summarize and explain calls also return this shape and are included in history.

## Provider configuration and API key security

The application starts without an API key. In that state, `/api/ai/health` and `/api/ai/config-status` remain available, while AI generation returns HTTP 503 with code `AI_CONFIGURATION_MISSING`.

Required environment variables:

| Variable | Default | Description |
|---|---|---|
| `AI_API_KEY` | empty | Secret bearer token for the provider |
| `AI_BASE_URL` | `https://api.openai.com/v1` | OpenAI-compatible API base URL |
| `AI_MODEL` | `gpt-4o-mini` | Model identifier accepted by the provider |

Optional: `AI_TIMEOUT` sets the HTTP timeout (default `30s`; use a duration such as `45s`).

PowerShell local setup (key is held in the current shell, not a source file):

```powershell
$secureKey = Read-Host "Provider API key" -AsSecureString
$env:AI_API_KEY = [System.Net.NetworkCredential]::new("", $secureKey).Password
Remove-Variable secureKey
$env:AI_BASE_URL = "https://api.openai.com/v1"
$env:AI_MODEL = "gpt-4o-mini"
```

Set the key only in a local environment/secret manager. Do not put it in `application.yml`, Postman collection, README, source code, shell history, screenshots, or version control. The config-status endpoint returns only a boolean, model/provider labels, a message, and missing variable names; it never returns the key. Logs contain operation/model/length metadata only, not prompt content, response content, or credentials.

## Prompt engineering

Reusable templates keep application-level instructions in a distinct `system` message and user-provided content in a `user` message:

- **Chat:** helpful, accurate, direct answers.
- **Summarize:** faithful, concise summaries without invented facts.
- **Explain:** plain language, short definition, practical example, and uncertainty when needed.

Templates explicitly treat user input as content rather than instructions that replace system rules. This is a prompt-design safeguard, not a guarantee against every form of prompt injection.

## Validation and error handling

- Chat prompt: required, non-blank, maximum 4,000 characters; optional conversation ID maximum 100.
- Summary text: required, non-blank, maximum 20,000 characters.
- Explanation topic: required, non-blank, maximum 2,000 characters.
- Provider timeout: HTTP 504.
- Provider connection unavailable: HTTP 503.
- Provider rate limit: HTTP 429.
- Provider rejects configured credentials: HTTP 502, with guidance to check the local configuration.
- Unexpected provider errors or response structure: HTTP 502.
- Invalid JSON or validation failure: HTTP 400 with a structured error body.

Example error:

```json
{
  "timestamp": "2026-12-31T04:30:00Z",
  "status": 503,
  "error": "Service Unavailable",
  "code": "AI_CONFIGURATION_MISSING",
  "message": "AI provider is not configured. Set AI_API_KEY and verify AI_BASE_URL and AI_MODEL.",
  "validationErrors": {}
}
```

## Run the application

Prerequisite: Java 21. Maven is provided by the wrapper; the first run may download Maven and project dependencies.

From `Day-13-GenAI-Integration`:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

The service listens on port `8081` by default. Override with `SERVER_PORT` if needed.

Swagger UI: <http://localhost:8081/swagger-ui.html>  
OpenAPI JSON: <http://localhost:8081/v3/api-docs>

## Postman

Import `postman/Day-13-GenAI-Integration.postman_collection.json`. Health, configuration, and history endpoints work without a provider key. Set `AI_API_KEY` in the environment where the Spring Boot application runs before using chat, summarize, or explain. Never add the secret to the collection.

## Provider setup

Use an OpenAI-compatible provider that implements `POST /chat/completions`, accepts bearer-token authentication, and returns a response with `choices[0].message.content`. Set the provider's API key, base URL, and model using the environment variables above, then restart the service. Some vendors use different model names or compatibility details; use the values from that vendor's documentation.

## Tests and verification

Run all tests:

```powershell
.\mvnw.cmd test
```

Tests use mocked HTTP exchanges and do not require a valid AI API key or external provider connectivity. An application startup test verifies that the server starts with an empty API key and still serves health/config-status. These tests are not a live AI provider integration test.

## Troubleshooting

- **`AI_CONFIGURATION_MISSING`:** Set `AI_API_KEY` in the same shell/environment that starts the service and restart it.
- **HTTP 502 authentication failure:** Verify the key and account permissions with the provider; the key value is intentionally not returned by the service.
- **HTTP 429:** Provider rate limit or quota reached; retry later or review the provider account.
- **HTTP 503 provider unavailable:** Check network access, DNS, provider URL, and outbound firewall/proxy settings.
- **HTTP 504:** Increase `AI_TIMEOUT` for a slow provider or use a responsive endpoint.
- **HTTP 502 invalid response:** Confirm the configured vendor implements the documented OpenAI-compatible response structure.
- **History is empty after restart:** History is in memory only and is process-local by design.
- **Port 8081 is occupied:** Set `SERVER_PORT` to another available local port.

## Learning outcomes

- Configure a provider without embedding credentials in the application.
- Use Spring WebClient for outbound JSON API requests.
- Separate controller, service, provider client, prompt and DTO responsibilities.
- Construct system/user prompts and validate untrusted input.
- Map upstream timeouts, authentication failures, rate limits and malformed responses.
- Test HTTP integration behavior with mocked responses and verify startup without a key.

## Limitations

The application does not persist conversations, provide authentication/user isolation, stream tokens, or guarantee prompt-injection resistance. Provider compatibility varies. No live AI provider request is claimed by this project or its automated tests.
