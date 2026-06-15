# ============================================================
# Multi-stage Dockerfile for jfinal-demo
# ============================================================
# Stage 1: Build the JFinal framework + demo app
# Stage 2: Minimal JRE 8 runtime image
# ============================================================

# ---- Stage 1: Build ----
FROM maven:3.9-eclipse-temurin-8 AS build
WORKDIR /build

# 1. Install the JFinal framework into the local Maven repo
#    (the demo pom depends on com.jfinal:jfinal:5.2.7)
COPY pom.xml ./jfinal-parent/pom.xml
COPY src ./jfinal-parent/src
RUN cd jfinal-parent && mvn install -DskipTests -q

# 2. Copy demo project and build the fat JAR
COPY examples/demo/pom.xml ./demo/pom.xml
RUN cd demo && mvn dependency:go-offline -q || true
COPY examples/demo/src ./demo/src
RUN cd demo && mvn clean package -DskipTests -q

# ---- Stage 2: Runtime ----
FROM eclipse-temurin:8-jre
LABEL maintainer="jfinal <jfinal@126.com>"
LABEL description="JFinal demo application"

WORKDIR /app
COPY --from=build /build/demo/target/app.jar /app/app.jar

EXPOSE 8080

# Default to production environment; override via -e APP_ENV=dev
ENV APP_ENV=prod

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
