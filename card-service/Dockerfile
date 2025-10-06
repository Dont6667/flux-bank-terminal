## Build stage
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY ../ /workspace
RUN mvn -q -DskipTests -f card-service/pom.xml package

## Runtime stage
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /workspace/card-service/target/card-service-1.0.0.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-Dfile.encoding=UTF-8", "-jar", "app.jar"]
