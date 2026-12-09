# syntax=docker/dockerfile:1
# ---------- Étape 1 : build (JDK + Maven wrapper) ----------
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
# Les dépendances sont téléchargées dans une couche à part : tant que pom.xml ne change pas,
# Docker réutilise le cache et le build est beaucoup plus rapide.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY src/ src/
# Les tests tournent dans la CI (GitHub Actions), pas dans l'image.
RUN ./mvnw -B -q package -DskipTests

# ---------- Étape 2 : image d'exécution minimale (JRE seul, utilisateur non-root) ----------
FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=build /app/target/ecommerce-backend.jar app.jar
USER app
EXPOSE 8080
# La JVM adapte sa mémoire à la limite du conteneur.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
HEALTHCHECK --interval=15s --timeout=3s --start-period=60s --retries=5 \
  CMD wget -qO- http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
