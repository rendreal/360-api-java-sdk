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

The token needs `write:packages` on the **rendreal** org, which owns the
`rendreal/packages` registry this SDK publishes to.

---

## Consuming a Release

Releases live in the rendreal GitHub Packages registry, so a consuming project
needs that repository declared alongside any it already uses:

```groovy
repositories {
    maven {
        name = "RendrealPackages"
        url uri("https://maven.pkg.github.com/rendreal/packages")
        credentials {
            username = project.findProperty("gpr.user") ?: System.getenv("USERNAME")
            password = project.findProperty("gpr.key") ?: System.getenv("TOKEN")
        }
    }
}

dependencies {
    implementation 'com.rendreal.artifex:360-api-java-sdk:1.0.0'
}
```

The credentials must be able to read packages in the rendreal org — a token
scoped only to mixam-platform will get a 401 from this registry.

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
| Publish target | GitHub Packages (`rendreal/packages`) | `~/.m2` (mavenLocal) |
| Version suffix | none | `-SNAPSHOT` appended |
| Java toolchain | 21 (strict) | Current installed JDK |
