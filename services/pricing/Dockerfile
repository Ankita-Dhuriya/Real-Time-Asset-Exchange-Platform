# Docker implementation placeholder: services/pricing/Dockerfile
FROM eclipse-temurin:21-jre

WORKDIR /app

ARG JAR_FILE=build/libs/pricing-1.0.0.jar

COPY ${JAR_FILE} app.jar

EXPOSE 8086

ENTRYPOINT ["java", "-jar", "app.jar"]