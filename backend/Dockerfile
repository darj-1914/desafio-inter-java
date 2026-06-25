FROM maven:3.9.8-eclipse-temurin-11 AS builder
WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -q clean package -DskipTests

FROM eclipse-temurin:11-jre
WORKDIR /app

COPY --from=builder /app/target/task-manager-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
