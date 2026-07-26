# Stage 1: Build the application
FROM maven:3.8.5-openjdk-17-slim AS build
WORKDIR /app
COPY pom.xml .
# Cache dependencies
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Runtime image
# Using eclipse-temurin as the openjdk official image is deprecated and occasionally not found on Docker Hub
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/concurrent-seat-booking-1.0-SNAPSHOT-jar-with-dependencies.jar app.jar

# Run the ConcurrencyTest by default so the user sees locking in action when container starts
CMD ["java", "-cp", "app.jar", "com.concurrent.booking.ConcurrencyTest"]
