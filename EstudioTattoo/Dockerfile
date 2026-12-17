# ---- Compilación ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
# Primero el pom para cachear las dependencias entre builds
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B package -DskipTests

# ---- Ejecución ----
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --uid 1001 estudio
COPY --from=build /app/target/*.jar app.jar
USER estudio
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
