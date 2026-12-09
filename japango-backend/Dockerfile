FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/japango-backend-1.0-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]