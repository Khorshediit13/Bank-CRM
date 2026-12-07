FROM maven:3.9.11-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src src
RUN mvn -B clean package

FROM eclipse-temurin:21-jre-jammy
RUN groupadd --system bankcrm && useradd --system --gid bankcrm bankcrm && mkdir -p /app/data/documents && chown -R bankcrm:bankcrm /app
WORKDIR /app
COPY --from=build --chown=bankcrm:bankcrm /build/target/bankcrm-1.0.0.jar app.jar
USER bankcrm
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
