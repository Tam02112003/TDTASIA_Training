# ---------- Stage 1: Build the application ----------
FROM maven:3.9.6-eclipse-temurin-21 AS build

LABEL author="ASUS"
WORKDIR /app

# Copy project config and download dependencies first (for cache)
COPY pom.xml ./
COPY .mvn .mvn
RUN mvn -B -C dependency:go-offline

# Copy source code and build
COPY src ./src
RUN mvn -B clean package -DskipTests


# ---------- Stage 2: Run the application ----------
FROM eclipse-temurin:21-jre
LABEL author="ASUS"
WORKDIR /app

# Copy built jar from previous stage
COPY --from=build /app/target/*.jar ./app.jar

# Expose the application port
EXPOSE 8080

# Start the Spring Boot application
ENTRYPOINT ["java","-jar","app.jar"]
