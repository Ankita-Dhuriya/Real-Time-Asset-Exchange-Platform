FROM eclipse-temurin:21-jre

WORKDIR /app

ARG JAR_FILE=build/libs/marketplace-1.0.0.jar

COPY ${JAR_FILE} app.jar

EXPOSE 8083

ENV JAVA_OPTS=""
ENV STARTUP_RETRY_MAX_ATTEMPTS="10"
ENV STARTUP_RETRY_DELAY_MS="2000"

HEALTHCHECK --interval=5s --timeout=5s --start-period=20s --retries=15 \
    CMD curl -fsS http://localhost:8083/actuator/health >/dev/null || exit 1

ENTRYPOINT ["sh", "-c", "attempt=1; max=${STARTUP_RETRY_MAX_ATTEMPTS:-10}; delay_ms=${STARTUP_RETRY_DELAY_MS:-2000}; delay_s=$(awk \"BEGIN {printf \\\"%.3f\\\", ${delay_ms}/1000}\"); while [ \"$attempt\" -le \"$max\" ]; do java $JAVA_OPTS -jar app.jar && exit 0; code=$?; if [ \"$attempt\" -eq \"$max\" ]; then exit \"$code\"; fi; echo \"Marketplace startup failed (attempt $attempt/$max, exit=$code); retrying in ${delay_s}s...\"; sleep \"$delay_s\"; attempt=$((attempt + 1)); done"]