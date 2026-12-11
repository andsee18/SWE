# base image
FROM maven:3.9.11-eclipse-temurin-21@sha256:6fdc855a6ed81d288ca7ca37ac6ff5e9308b612485c0801d70b25a858c83d237 AS build
WORKDIR /app

# copy Maven project descriptor
COPY pom.xml ./
RUN mvn --batch-mode dependency:go-offline

# copy source and build
COPY src ./src
RUN mvn --batch-mode package -DskipTests

# run image
FROM eclipse-temurin:21-jre-jammy@sha256:a1f290685211bdddc1bae17d9de360807e6e2c21db84111d9420416786905e9c
WORKDIR /app
COPY --from=build /app/target/backendjava-0.0.1-SNAPSHOT.jar app.jar

# env variables
ENV SERVER_PORT=5000
EXPOSE 5000

ENTRYPOINT ["java", "-jar", "app.jar"]
