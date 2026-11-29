# Etapa 1: compilar el proyecto
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -q -B dependency:go-offline

COPY src ./src

RUN mvn clean package -DskipTests

# Etapa 2: ejecutar la aplicación
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/RecetaYa.jar app.jar

ENV DB_URL="jdbc:postgresql://host.docker.internal:5433/recetaya"
ENV DB_USER="recetaya"
ENV DB_PASSWORD="RecetaYa123!"

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
