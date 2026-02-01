# Multi-stage Dockerfile
FROM gradle:9.3-jdk17 as builder
WORKDIR /home/gradle/project
COPY . /home/gradle/project
RUN gradle clean bootJar --no-daemon

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /home/gradle/project/build/libs/*.jar app.jar
EXPOSE 9090
ENTRYPOINT ["sh", "-c", "java -jar /app/app.jar"]
