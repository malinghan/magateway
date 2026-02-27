# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

MaGateway is a lightweight, high-performance API gateway built with Spring Boot 4.0.3 and Spring WebFlux. It uses a reactive programming model and provides a plugin-based architecture for routing and proxying requests.

## Build and Development Commands

### Build and Package
```bash
./mvnw clean package
```

### Run Application
```bash
./mvnw spring-boot:run
```

The gateway will start on port 8888 by default.

### Run Tests
```bash
./mvnw test
```

### Run a Single Test
```bash
./mvnw test -Dtest=MagatewayApplicationTests
```

### Clean Build
```bash
./mvnw clean install
```

### Compile Only
```bash
./mvnw clean compile
```

## Architecture

### Core Components

1. **GatewayWebHandler** (`web/handler/GatewayWebHandler.java`)
   - Main entry point for all gateway requests
   - Handles requests to `/gw/**` paths
   - Executes filter chain followed by plugin chain

2. **GatewayFilter** Interface
   - Used for request/response preprocessing
   - Filters execute before and after plugin chain
   - Examples: `DemoFilter`, `GatewayWebFilter`, `GatewayPostWebFilter`

3. **GatewayPlugin** Interface
   - Implements routing and proxying logic
   - Uses chain of responsibility pattern
   - Current plugins: `DirectPlugin`

4. **GatewayPluginChain** Interface
   - Manages plugin execution order
   - Default implementation: `DefaultGatewayPluginChain`

5. **AbstractGatewayPlugin** Base Class
   - Template for creating new plugins
   - Provides `doSupport()` and `doHandle()` methods

### Request Flow

```
Client Request
    ↓
GatewayWebHandler (/gw/**)
    ↓
Filter Chain (DemoFilter → GatewayWebFilter → GatewayPostWebFilter)
    ↓
Plugin Chain (DirectPlugin → ...)
    ↓
Backend Service / Response
```

## Project Structure

```
src/main/java/com/malinghan/magateway/
├── MagatewayApplication.java          # Application entry point
├── GatewayConfig.java                 # Gateway configuration
├── GatewayFilter.java                 # Filter interface
├── GatewayPlugin.java                 # Plugin interface
├── GatewayPluginChain.java            # Plugin chain interface
├── AbstractGatewayPlugin.java         # Abstract plugin base class
├── DefaultGatewayPluginChain.java     # Default plugin chain implementation
├── filter/
│   └── DemoFilter.java                # Demo filter for testing
├── plugin/
│   └── DirectPlugin.java              # Direct proxy plugin
└── web/
    ├── handler/
    │   └── GatewayWebHandler.java     # Main web handler
    └── filter/
        ├── GatewayWebFilter.java      # Pre-processing filter
        └── GatewayPostWebFilter.java  # Post-processing filter
```

## Configuration

### application.yml

```yaml
spring:
  application:
    name: magateway

server:
  port: 8888                 # Gateway port

maregistry:
  servers: http://localhost:8484  # Registry center (for future MaRpc plugin)
```

## Plugins

### DirectPlugin

Handles requests to `/gw/direct/{service}`.

**Without backend parameter** (echo mode):
```bash
curl -X POST http://localhost:8888/gw/direct/test \
  -H "Content-Type: application/json" \
  -d '{"test":"hello"}'
```

**With backend parameter** (proxy mode):
```bash
curl -X POST "http://localhost:8888/gw/direct/test?backend=http://httpbin.org/post" \
  -H "Content-Type: application/json" \
  -d '{"test":"hello"}'
```

## Adding New Components

### Creating a New Filter

```java
@Slf4j
@Component
@Order(10)  // Execution order
public class CustomFilter implements GatewayFilter {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange) {
        // Your filter logic here
        return Mono.empty();
    }
}
```

### Creating a New Plugin

```java
@Slf4j
@Component("custom")
public class CustomPlugin extends AbstractGatewayPlugin {

    @Override
    public String getName() {
        return "custom";
    }

    @Override
    protected boolean doSupport(ServerWebExchange exchange) {
        return exchange.getRequest().getPath().value()
                .startsWith(GATEWAY_PREFIX + "/custom/");
    }

    @Override
    protected Mono<Void> doHandle(ServerWebExchange exchange, GatewayPluginChain chain) {
        // Your plugin logic here
        return chain.handle(exchange);
    }
}
```

## Testing

### HTTP Test File

Use `gw.http` file with IntelliJ IDEA or VS Code REST Client plugin for manual testing.

### Unit Tests

Run all tests:
```bash
./mvnw test
```

## Response Headers

The gateway adds custom headers to responses:
- `ma.gw.version`: Gateway version (1.0.0)
- `ma.gw.plugin`: Name of the plugin that handled the request

## Technology Stack

- **Java 17**: Programming language
- **Spring Boot 4.0.3**: Application framework
- **Spring WebFlux**: Reactive web framework
- **Project Reactor**: Reactive programming library
- **Lombok**: Code simplification
- **Maven**: Build tool

## Development Notes

- All plugins must extend `AbstractGatewayPlugin`
- Filters use `@Order` annotation to control execution sequence
- The gateway uses reactive programming (Mono/Flux) - avoid blocking operations
- Request paths must start with `/gw/` to be handled by the gateway
- Use `WebClient` for making HTTP requests (not `RestTemplate`)

## Next Steps (from PLAN.md)

1. Implement additional filters (authentication, rate limiting)
2. Add MaRpc plugin with service discovery
3. Implement load balancing strategies
4. Add monitoring and metrics
5. Implement circuit breaker and fault tolerance
