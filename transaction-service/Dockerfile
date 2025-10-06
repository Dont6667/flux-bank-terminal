## Build stage
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY ../ /workspace
RUN mvn -q -DskipTests -f transaction-service/pom.xml package

## Runtime stage
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /workspace/transaction-service/target/transaction-service-1.0.0.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-Dfile.encoding=UTF-8", "-jar", "app.jar"]
