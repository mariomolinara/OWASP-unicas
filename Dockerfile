# ─────────────────────────────────────────────────────────────────────────────
# STAGE 1 – BUILD
# Use the official Maven image that already includes JDK 17.
# This stage compiles the source code and produces the fat JAR.
# The image is named "builder" so that Stage 2 can copy from it.
# ─────────────────────────────────────────────────────────────────────────────
FROM maven:3.9.6-eclipse-temurin-17 AS builder

# Set the working directory inside the container for this stage.
WORKDIR /app

# Copy the Maven descriptor first.
# Docker caches each layer independently: if pom.xml has not changed,
# the "mvn dependency:go-offline" layer is reused (faster rebuilds).
COPY pom.xml .

# Download all dependencies declared in pom.xml into the local repository
# that lives inside this layer. Network access is only needed here.
RUN mvn dependency:go-offline -B

# Now copy the entire source tree.
COPY src ./src

# Compile, run tests, and package the application into a single executable JAR.
# The JAR will be placed in /app/target/OWASP-0.0.1-SNAPSHOT.jar
RUN mvn clean package -B

# ─────────────────────────────────────────────────────────────────────────────
# STAGE 2 – RUNTIME
# Use the much smaller JRE-only image.  The full JDK and Maven toolchain from
# Stage 1 are discarded; only the compiled JAR is copied over.
# This keeps the final image lean (~200 MB instead of ~600 MB).
# ─────────────────────────────────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-jammy

# Metadata labels (visible with "docker inspect")
LABEL maintainer="Security Laboratory – University of Cassino"
LABEL description="OWASP Biblioteca – intentionally vulnerable Spring Boot app for educational use"
LABEL version="0.0.1"

# Create a dedicated non-root user and group.
# Running as root inside containers is a security anti-pattern.
RUN groupadd --system appgroup && useradd --system --gid appgroup appuser

# Application directory inside the container
WORKDIR /app

# Copy only the fat JAR produced by Stage 1
COPY --from=builder /app/target/OWASP-0.0.1-SNAPSHOT.jar app.jar

# Give ownership to the non-root user
RUN chown appuser:appgroup app.jar

# Switch to the non-root user for all subsequent commands and at runtime
USER appuser

# Document that the application listens on port 8080.
# EXPOSE is informational; the actual port mapping is done in docker-compose.yml
EXPOSE 8080

# Health check: Docker will poll this endpoint every 30 s.
# After 3 consecutive failures the container is marked "unhealthy".
HEALTHCHECK --interval=30s --timeout=5s --start-period=30s --retries=3 \
    CMD wget -qO- http://localhost:8080/actuator/health || exit 1

# Entry point: launch the JAR with the JVM.
# -Djava.security.egd speeds up startup on headless servers by using /dev/urandom.
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

