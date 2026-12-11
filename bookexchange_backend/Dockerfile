# base image
FROM eclipse-temurin:21-jdk-jammy@sha256:d8f38a1b0dd10ea48bfdd161614157d29ef6154ca86371446dcd54cadcda8faf AS build
WORKDIR /app

# copy maven wrapper and pom
COPY .mvn/ .mvn
COPY mvnw pom.xml ./
RUN ./mvnw dependency:go-offline

# copy source and build
COPY src ./src
RUN ./mvnw package -DskipTests

# run image
FROM eclipse-temurin:21-jre-jammy@sha256:a1f290685211bdddc1bae17d9de360807e6e2c21db84111d9420416786905e9c
WORKDIR /app
COPY --from=build /app/target/backendjava-0.0.1-SNAPSHOT.jar app.jar

# env variables
ENV SERVER_PORT=5000
EXPOSE 5000

ENTRYPOINT ["java", "-jar", "app.jar"]
