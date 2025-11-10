FROM eclipse-temurin:17-jdk-jammy
WORKDIR /app
COPY . .
RUN ./gradlew clean bootJar --no-daemon
EXPOSE 8080
CMD ["java", "-jar", "build/libs/taskmanager-0.0.1-SNAPSHOT.jar"]
