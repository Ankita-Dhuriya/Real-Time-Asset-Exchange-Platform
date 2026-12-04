# Docker implementation placeholder: services/reservation/Dockerfile

FROM eclipse-temurin:21-jre

WORKDIR /app

ARG JAR_FILE=build/libs/reservation-1.0.0.jar

COPY ${JAR_FILE} app.jar

EXPOSE 8084

ENTRYPOINT ["java", "-jar", "app.jar"]