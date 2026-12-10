# Dockerfile for transaction-service (Spring Boot) — Multi-stage optimized build
FROM eclipse-temurin:17-jdk AS build

RUN apt-get update && apt-get install -y maven && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY . .

RUN mvn -N install -DskipTests
RUN mvn -f common/pom.xml clean install -DskipTests
RUN mvn -f transaction-service/pom.xml clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/transaction-service/target/transaction-service-1.0.0-SNAPSHOT.jar app.jar
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "app.jar"]