# Multi-stage Dockerfile - Build locally first
FROM eclipse-temurin:17-jre
WORKDIR /app
# Copy the pre-built jar file
COPY build/libs/*.jar app.jar
EXPOSE 9090
ENTRYPOINT ["sh", "-c", "java -jar /app/app.jar"]
