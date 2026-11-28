# payment-service

A mock Spring Boot 4 service for [CVE Auto-Fix](https://github.com/leonalessio/leonalessio-acs-project). Lists payment methods (`GET /payment-methods`) and quotes fees (`POST /payments/quote`, with an optional `Idempotency-Key` header).

It carries deliberately old dependencies. Don't upgrade them by hand: the pipeline's evaluation compares its results with the expected outcomes below.

## Planted vulnerabilities

| Planted dependency | Level | Expected outcome |
| --- | --- | --- |
| `commons-collections:commons-collections` 3.2.1, used by `IdempotencyCache` (CVE-2015-7501 CRITICAL, CVE-2015-6420 HIGH) | 1: declared directly, no code change | Fixed in attempt 1 (catalog bump to 3.2.2) |
| `org.yaml:snakeyaml` 1.33, used through `new Constructor(PaymentMethods.class)` in `PaymentMethodCatalog` (CVE-2022-1471, HIGH) | 3: the fix needs a code change | Fixed after a repair attempt: 2.0 removes `Constructor(Class)`, so the bump fails to compile until the code passes `LoaderOptions` |

Each planted library has its own tests, so a bump that breaks it fails the build.

## Build

```bash
./gradlew build
```

Dependency versions live in `gradle/libs.versions.toml`, and locking is on: after changing a version, rewrite the lockfile with

```bash
./gradlew resolveAndLockAll --write-locks
```

`gradle.lockfile` is what Trivy scans. The `Dockerfile` builds on `eclipse-temurin:21-jdk` and runs on an old, pinned `eclipse-temurin:21.0.5_11-jre` image, so the image scan has base-image CVEs to report.

## Rules for the pipeline

The CVE Auto-Fix pipeline may edit `gradle/libs.versions.toml`, `gradle.lockfile`, `build.gradle.kts` and `src/main/**`. It never edits `src/test/**`, the Gradle wrapper, `settings.gradle.kts`, `.github/**` or the `Dockerfile`.
