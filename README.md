# payment-service

A mock Spring Boot 4 service for [CVE Auto-Fix](https://github.com/leonalessio/leonalessio-acs-project). Lists payment methods (`GET /payment-methods`) and quotes fees (`POST /payments/quote`, with an optional `Idempotency-Key` header).

Its dependencies are deliberately old: CVE Auto-Fix uses this service as a test case, and the expected results are kept outside this repo. Don't upgrade them by hand.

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
