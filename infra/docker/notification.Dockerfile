# Docker implementation placeholder: infra/docker/notification.Dockerfile
FROM gradle:8.13-jdk21 AS builder

WORKDIR /workspace

COPY . .

RUN gradle :services:notification:build \
    --no-daemon \
    -x test

FROM eclipse-temurin:21-jre

WORKDIR /app

RUN useradd --system --create-home --uid 10001 appuser

COPY --from=builder \
    /workspace/services/notification/build/libs/*.jar \
    /app/app.jar

RUN chown -R appuser:appuser /app

USER appuser

ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0"

EXPOSE 8087

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]