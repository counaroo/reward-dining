# Utilisation d'une image Java 17 (ou ta version actuelle)
FROM eclipse-temurin:17-jdk-alpine
VOLUME /tmp
# On définit un argument pour le JAR
ARG JAR_FILE=target/*.jar
COPY ${JAR_FILE} app.jar
# On lance l'application
ENTRYPOINT ["java", "-jar", "/app.jar"]