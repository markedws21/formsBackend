# ---------- Compilación ----------
FROM eclipse-temurin:17-jdk AS build
WORKDIR /src
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY src/ src/
RUN ./mvnw -B -q package -DskipTests

# ---------- Ejecución ----------
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN groupadd --system luckyrq && useradd --system --gid luckyrq luckyrq \
    && mkdir -p /app/data/adjuntos && chown -R luckyrq:luckyrq /app
COPY --from=build /src/target/formsbackend-*.jar /app/app.jar
USER luckyrq
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
