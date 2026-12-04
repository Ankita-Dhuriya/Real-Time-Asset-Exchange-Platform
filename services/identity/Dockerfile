# Docker implementation placeholder: services/identity/Dockerfile
FROM gradle:8.13-jdk21 AS builder

WORKDIR /workspace

COPY . .

RUN gradle bootJar --no-daemon


FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder \
    /workspace/build/libs/*.jar \
    app.jar

EXPOSE 8081

ENV JAVA_OPTS=""

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]