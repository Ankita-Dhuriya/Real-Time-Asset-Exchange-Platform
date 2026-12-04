# Docker implementation placeholder: services/marketplace/Dockerfile

FROM eclipse-temurin:21-jre

WORKDIR /app

ARG JAR_FILE=build/libs/marketplace-1.0.0.jar

COPY ${JAR_FILE} app.jar

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.jar"]