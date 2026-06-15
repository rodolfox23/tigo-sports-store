FROM eclipse-temurin:17-jre

WORKDIR /app

COPY backend/tigo-sports-store-api/build/libs/tigo-sports-store-api-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
