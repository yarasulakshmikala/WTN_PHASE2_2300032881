FROM eclipse-temurin:21-jre
WORKDIR /app
COPY marks-service/target/marks-service-1.0.0.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
