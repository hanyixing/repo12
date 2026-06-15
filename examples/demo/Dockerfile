# syntax=docker/dockerfile:1

# =========================================================================
# Stage 1 — build the runnable uber-jar
#
# Only THIS example module is compiled. The JFinal framework itself
# (com.jfinal:jfinal:5.2.7) is a released artifact and is resolved from
# Maven Central through the Aliyun HTTPS mirror (see maven-settings.xml);
# it is NOT rebuilt here. This keeps the image build fast and avoids the
# framework's GPG/source plugins (bound to the verify phase on the root pom).
# =========================================================================
FROM maven:3.9-eclipse-temurin-8 AS build
WORKDIR /build

# HTTPS-only mirror, contains no credentials.
COPY maven-settings.xml ./maven-settings.xml

# Warm the dependency cache first so rebuilds that only touch src/ are fast.
# Non-fatal: anything go-offline misses is fetched by the package step below.
COPY pom.xml ./pom.xml
RUN mvn -s maven-settings.xml -B -ntp -DskipTests dependency:go-offline \
 || echo "go-offline incomplete; the package step will fetch the rest"

# Compile + shade into target/app.jar (finalName=app in pom.xml).
COPY src ./src
RUN mvn -s maven-settings.xml -B -ntp -DskipTests clean package

# =========================================================================
# Stage 2 — minimal runtime
# =========================================================================
FROM eclipse-temurin:8-jre AS runtime
WORKDIR /app

# curl backs the container HEALTHCHECK below.
RUN apt-get update \
 && apt-get install -y --no-install-recommends curl \
 && rm -rf /var/lib/apt/lists/*

COPY --from=build /build/target/app.jar ./app.jar

# Default to the prod profile inside containers; override with -e APP_ENV=test.
# JAVA_OPTS lets callers tune the JVM without rebuilding the image.
ENV APP_ENV=prod \
    JAVA_OPTS=""

# The listening port is fixed at 8080 by undertow.txt; the host maps it outward.
EXPOSE 8080

HEALTHCHECK --interval=10s --timeout=3s --start-period=40s --retries=6 \
  CMD curl -fsS http://localhost:8080/health || exit 1

# exec form: the JVM becomes PID 1 and receives SIGTERM for clean shutdown.
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
