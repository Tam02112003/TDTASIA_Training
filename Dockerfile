FROM maven:3.9.6-eclipse-temurin-21 AS build

LABEL author="ASUS"
WORKDIR /app
COPY pom.xml ./
COPY .mvn .mvn
RUN mvn -B -C dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre
LABEL author="ASUS"
WORKDIR /app

COPY --from=build /app/target/*.jar ./app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]

# docker build -t  demo-app:feature-Learn-Docker.
# docker run --rm -p 8080:8080 demo-app:feature-Learn-Docker