# Multi-stage Docker build AoS Helper -sovellukselle.
# Vaatimus: toimiva Dockerfile.

# 1) Build
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace

# Hyödynnetään Mavenin välimuistia
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B -Pproduction package -DskipTests

# 2) Runtime
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /workspace/target/aos-helper-1.0.0.jar app.jar

EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=prod

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
