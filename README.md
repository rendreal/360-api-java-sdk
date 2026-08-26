# 360-api-java-sdk

Java SDK for the Rendreal 360 API, auto-generated from the OpenAPI schema.

## Requirements

- Java 21+ (CI/release); any installed JDK when using `-Plocal` (see below)
- Gradle

---

## Standard Build (CI / Release)

> Standard builds and releases are preformed using the GitHub Action "Release 360-api-java-sdk"

The default build fetches the OpenAPI schema from production and publishes to GitHub Packages.

```bash
./gradlew build
```

To publish a release:

```bash
GITHUB_ACTOR=<username> GITHUB_TOKEN=<token> ./gradlew publish
```

The token needs `write:packages` on `rendreal/360-api-java-sdk`, which hosts
the registry this SDK publishes to.

---

## Consuming a Release

Releases are published to this repository's GitHub Packages registry, so a
consuming project needs it declared alongside any repositories it already uses:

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
    implementation 'com.rendreal.artifex:360-api-java-sdk:1.0.1'
}
```

### Credentials are required even though the package is public

GitHub's Maven registry does not support anonymous downloads — unlike the
container registry, there is no unauthenticated read. Per GitHub's own
documentation, *"you need an access token to publish, install, and delete
private, internal, and public packages."*

So "public" here means **any GitHub user can consume it**, not that no
credentials are needed. Consumers must supply:

- `gpr.user` — any GitHub username
- `gpr.key` — a personal access token with the `read:packages` scope

A classic PAT with only `read:packages` is sufficient; the token does not need
membership of the rendreal org, and it grants no access to anything else here.

> Versions up to and including `1.0.0` were published to the private
> `rendreal/packages` registry and remain private. Consumers on `1.0.0` should
> move to `1.0.1` or later.

---

## Local Development Workflow

Use the `-Plocal` flag to work against a local API server and publish to your local Maven repository instead of GitHub Packages. This avoids touching production and does not require GitHub credentials.

### 1. Generate and publish to `~/.m2`

With a local API server running at `http://localhost:8081/api/schema`:

```bash
./gradlew publish -Plocal
```

This will:
- Append `-SNAPSHOT` to the version (e.g. `1.0.0-SNAPSHOT`)
- Fetch the OpenAPI schema from `http://localhost:8081/api/schema`
- Publish the JAR to your local Maven repository (`~/.m2`)

### 2. Override the schema URL

If your local server runs on a different port or path:

```bash
./gradlew publish -Plocal -PapiSpecUrl=http://localhost:9090/api/schema
```

### 3. Use a local schema file instead

Uncomment the `inputSpec` line in `build.gradle` and comment out `remoteInputSpec`:

```groovy
// inputSpec = "$projectDir/api-schema.json"
```

Then download the schema and run:

```bash
./gradlew publish -Plocal
```

### 4. Consume the snapshot in another project

Add `mavenLocal()` to the consuming project's repositories and reference the snapshot version:

```groovy
repositories {
    mavenLocal()
    // ...
}

dependencies {
    implementation 'com.rendreal.artifex:360-api-java-sdk:1.0.0-SNAPSHOT'
}
```

---

## Configuration Summary

| Property | Default | With `-Plocal` |
|---|---|---|
| Schema source | `https://360.prod.rendreal.ai/api/schema` | `http://localhost:8081/api/schema` (overridable via `-PapiSpecUrl`) |
| Publish target | GitHub Packages (`rendreal/360-api-java-sdk`) | `~/.m2` (mavenLocal) |
| Version suffix | none | `-SNAPSHOT` appended |
| Java toolchain | 21 (strict) | Current installed JDK |
