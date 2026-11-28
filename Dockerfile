# Build on the current JDK image; run on an older, pinned JRE image so the
# image scan has base-image CVEs to report.
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY gradlew settings.gradle.kts settings-gradle.lockfile build.gradle.kts gradle.lockfile ./
COPY gradle gradle
RUN ./gradlew --no-daemon dependencies > /dev/null
COPY src src
RUN ./gradlew --no-daemon bootJar -x test

# Pinned on purpose to an old release (January 2025); never updated by the pipeline.
FROM eclipse-temurin:21.0.5_11-jre@sha256:e611c3a9637c95ed2dbfd3114402b6e8f62aa5f7cccd22e06015944df7783ef3
WORKDIR /app
COPY --from=build /workspace/build/libs/app.jar app.jar
USER 1000:1000
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
