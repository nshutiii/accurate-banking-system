# Stage 1: Build the application
FROM maven:3.9-eclipse-temurin-11 AS builder

WORKDIR /app

COPY pom.xml .
COPY src ./src

# Build the application
# Use -DskipTests to skip tests during build, as tests might require database connection or specific environment
# Use -f pom.xml to specify the pom file
RUN mvn clean install -DskipTests

FROM eclipse-temurin:11-jre

WORKDIR /app

# Copy the JAR file and dependencies from the builder stage
COPY --from=builder /app/target/*.jar app.jar
COPY --from=builder /app/target/lib ./lib

# Command to run the application
# Specify classpath to include the lib directory
CMD ["java", "-cp", "app.jar:lib/*", "com.accuratebank.Main"]
