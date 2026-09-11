FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml /workspace/pom.xml
COPY backend/incident-service/pom.xml /workspace/backend/incident-service/pom.xml
COPY backend/notification-service/pom.xml /workspace/backend/notification-service/pom.xml
COPY backend/incident-service/src /workspace/backend/incident-service/src
RUN mvn -pl backend/incident-service -am -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 10001 spring
COPY --from=build /workspace/backend/incident-service/target/incident-service-*.jar app.jar
USER spring
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
