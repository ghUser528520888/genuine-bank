# Dockerfile for auth-service (Spring Boot)
# Naive single-stage build — no multi-stage optimization, no layer caching

FROM eclipse-temurin:17-jdk

# Install Maven manually (no cache)
RUN apt-get update && apt-get install -y maven && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Copy the entire project (no .dockerignore optimization)
COPY . .

# Install parent POM (no cache)
RUN mvn -N install -DskipTests

# Build common module first (no cache)
RUN mvn -f common/pom.xml clean install -DskipTests

# Build auth-service (no cache, no offline mode)
RUN mvn -f auth-service/pom.xml clean package -DskipTests

# Expose port
EXPOSE 8081

# Run the application
ENTRYPOINT ["java", "-jar", "auth-service/target/auth-service-1.0.0-SNAPSHOT.jar"]