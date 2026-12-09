# 360-api-java-sdk

Java client for the **Rendreal 360 API**'s tenant API: what a tenant (or a partner acting for one) calls to manage
designs, orders, products and distributors. It is generated from the tenant subset of the API's OpenAPI schema; the
admin and editor APIs are not in it. mixam-shop uses it for Artifex designs (create, delete, prepress) and their
geometry models.

## Coordinates

Published to this repository's GitHub Packages registry:

```groovy
repositories {
    maven {
        name = "Rendreal360ApiJavaSdk"
        url uri("https://maven.pkg.github.com/rendreal/360-api-java-sdk")
        credentials {
            username = project.findProperty("gpr.user") ?: System.getenv("USERNAME")
            password = project.findProperty("gpr.key") ?: System.getenv("TOKEN")
        }
    }
}

dependencies {
    implementation 'com.rendreal.artifex:360-api-java-sdk:<version>' // the latest v<version> tag
}
```

### Credentials are required even though the package is public

GitHub's Maven registry does not support anonymous downloads: *"you need an access token to publish, install, and
delete private, internal, and public packages."* So "public" means **any GitHub user can consume it**, with:

- `gpr.user`: any GitHub username
- `gpr.key`: a personal access token with the `read:packages` scope

The token does not need membership of the rendreal org, and it grants no access to anything else here.

> Versions up to and including `1.0.0` were published to the private `rendreal/packages` registry and remain private.

## Runtime requirements

- Java 21 or later.
- Spring Framework 6.2 or 7.x (`spring-web`, `spring-context`), Jackson 2 (`jackson-databind`,
  `jackson-datatype-jsr310`) and `jakarta.annotation-api`. The jar declares no dependencies: the consuming application
  supplies these, so it never brings its own Spring or Jackson. CI runs the tests on Spring 6.2 and 7.0.

## Schema

- File: [`src/main/openapi/tenant.json`](src/main/openapi/tenant.json), the tenant subset of the API's schema, as
  served by the API at `/api/schema/tenant` (production: <https://360.prod.rendreal.ai/api/schema/tenant>). The API
  generates it from its controllers (rendreal-360-api, springdoc).
- Fetched: 2026-12-08, from production.
- Local changes: **none**. The file is as downloaded.

The build never fetches the schema: it generates from the committed file, so the same commit always builds the same
SDK. To refresh it, download the new file over this one in a commit of its own, and review the diff as the change to
the SDK's API:

```bash
curl -sSf -o src/main/openapi/tenant.json https://360.prod.rendreal.ai/api/schema/tenant
# or from a local API server: curl -sSf -o src/main/openapi/tenant.json http://localhost:8081/api/schema/tenant
```

Up to 1.0.x the build downloaded the full schema (`/api/schema`, admin API included) from production on every build,
and that schema was not kept.

## What is generated

The **full client**: the API classes (`com.rendreal.artifex.api`, e.g. `TenantManagementApi`), the
`com.rendreal.artifex.invoker.ApiClient` they share, and the models (`com.rendreal.artifex.model`, with builders).
Generation runs on every build with openapi-generator (version and options in [`build.gradle`](build.gradle), `java`
generator, `resttemplate` library, Jakarta EE, `java.time`, Jackson). Generated sources are written to
`build/generated/openapi` and are not committed.

## Using the client

Build one `ApiClient` on your own `RestTemplate`, so your timeouts, interceptors and message converters apply, then
pass it to the API classes. The API uses OAuth2 client credentials: give the client a token supplier once, so each call
uses a current token without changing the shared client:

```java
final ApiClient apiClient = new ApiClient(restTemplate);
apiClient.setBasePath("https://360.prod.rendreal.ai");
apiClient.setBearerToken(tokenSupplier); // e.g. from Spring Security's OAuth2AuthorizedClientManager

final TenantManagementApi tenantManagement = new TenantManagementApi(apiClient);
```

Don't use the no-argument `ApiClient()` constructor: it builds a bare `RestTemplate` of its own.

Models use `java.time` types, so the `RestTemplate`'s Jackson `ObjectMapper` needs the `JavaTimeModule`.

### Thread safety

An `ApiClient` and the API classes built on it are safe to share between threads **only if they are configured once
and never changed afterwards**: the base path, credentials, default headers and date format are plain mutable fields.

- Credentials that never change, or a token supplier: build one `ApiClient` at startup and share it (a Spring bean).
- Credentials chosen per call (per-tenant credentials, for instance): build a new `ApiClient` on the shared
  `RestTemplate` for each call. It's cheap. Never change a shared one.

## Building and releasing

```bash
./gradlew build             # generate, compile, and run the smoke test on Spring 6.2
./gradlew build -Pspring7   # still compiled against Spring 6.2, but the tests run on Spring 7
./gradlew publishToMavenLocal -Plocal   # a -SNAPSHOT of the current version in ~/.m2, to try in a consumer
```

`ApiClientSmokeTest` creates a design through the generated client against `MockRestServiceServer` and checks the
request (bearer token from the supplier, JSON body) and the parsed response. `-Pspring7` doesn't recompile: it only
moves the Spring jars on the test runtime classpath to 7.0, so it runs the bytecode we release on Spring 7, as a Boot 4
consumer would. A test checks that the move happened.

To release, run the **Release** workflow (Actions → Release → Run workflow) on `main`. It builds and publishes the
version in `gradle.properties`, tags it `v<version>`, and commits the next patch version. Bump the major version in
`gradle.properties` before releasing changes that break consumers, such as a schema refresh that removes or retypes
models, or a generator upgrade.
