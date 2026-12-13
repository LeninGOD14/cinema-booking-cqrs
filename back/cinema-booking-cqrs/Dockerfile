FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN sh gradlew dependencies --no-daemon
COPY src src
RUN sh gradlew bootJar --no-daemon

FROM eclipse-temurin:25-jre
WORKDIR /application
COPY --from=build /workspace/build/libs/*-SNAPSHOT.jar application.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "application.jar"]
