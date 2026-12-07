# Docker implementation placeholder: services/notification/Dockerfile

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY build/libs/notification-1.0.0.jar app.jar

EXPOSE 8087

ENTRYPOINT ["java", "-jar", "app.jar"]