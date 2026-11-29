# Etapa 1: compilar el proyecto con Maven y JDK 21
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -q -B -ntp dependency:go-offline

COPY src ./src
RUN mvn -B -ntp clean package -DskipTests

# Etapa 2: imagen final liviana, sin Maven y sin secretos embebidos
FROM eclipse-temurin:21-jre

LABEL org.opencontainers.image.source="https://github.com/elmigui/Receta-Ya"
LABEL org.opencontainers.image.title="recetaya-auth"

WORKDIR /app

# Usuario no root para reducir el impacto de una vulnerabilidad.
RUN groupadd --system app && useradd --system --gid app app

COPY --from=build --chown=app:app /app/target/RecetaYa.jar app.jar

USER app

ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError -Djava.security.egd=file:/dev/./urandom"

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
