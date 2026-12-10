# Dockerfile for customer-service (Spring Boot) — Multi-stage optimized build
# Stage 1: Build (uses full JDK)
# Stage 2: Runtime (uses slim JRE — much smaller image)

# Stage 1: Build
FROM eclipse-temurin:17-jdk AS build

# Install Maven
RUN apt-get update && apt-get install -y maven && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copy entire project
COPY . .

# Install parent POM
RUN mvn -N install -DskipTests -o 2>/dev/null || mvn -N install -DskipTests

# Build common module
RUN mvn -f common/pom.xml clean install -DskipTests -o 2>/dev/null || mvn -f common/pom.xml clean install -DskipTests

# Build customer-service
RUN mvn -f customer-service/pom.xml clean package -DskipTests -o 2>/dev/null || mvn -f customer-service/pom.xml clean package -DskipTests

# Stage 2: Runtime (slim JRE — much smaller image)
FROM eclipse-temurin:17-jre

WORKDIR /app

# Copy only the built JAR from build stage
COPY --from=build /app/customer-service/target/customer-service-1.0.0-SNAPSHOT.jar app.jar

# Expose port
EXPOSE 8082

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]