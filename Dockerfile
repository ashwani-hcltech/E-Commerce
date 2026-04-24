# Multi-stage Dockerfile: build the JAR with Maven, then run with a lightweight JRE
FROM maven:3.9.4-eclipse-temurin-17 AS build
WORKDIR /workspace
# Copy everything and build
COPY . /workspace
RUN mvn -DskipTests package

# Runtime image
FROM eclipse-temurin:17-jre
WORKDIR /app
# Copy wait-for script
COPY wait-for.sh /app/wait-for.sh
RUN chmod +x /app/wait-for.sh

COPY --from=build /workspace/target/demo-0.0.1-SNAPSHOT.jar /app/app.jar
EXPOSE 8081

# Entrypoint: wait for Postgres then Kafka then start the app (each wait has a 60s timeout)
ENTRYPOINT ["/app/wait-for.sh", "db", "5432", "60", "--", "/app/wait-for.sh", "kafka", "9092", "60", "--", "java", "-jar", "/app/app.jar"]
