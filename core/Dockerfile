# Build multi-étapes : Maven dans une image de build, puis Payara 6 en image d'exécution.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml ./pom.xml
COPY core/pom.xml ./core/pom.xml
RUN mvn -q -B -pl core -am dependency:go-offline
COPY core/src ./core/src
RUN mvn -q -B -pl core -am package -DskipTests

# Vérifier le tag exact sur Docker Hub (payara/server-full 6.x)
FROM payara/server-full:6.2024.6
# Déploiement automatique des WAR placés dans ce répertoire
COPY --from=build --chown=payara:payara /src/core/target/jobconnect-core.war /opt/payara/deployments/
COPY payara/post-boot.asadmin /opt/payara/config/post-boot.asadmin
ENV POSTBOOT_COMMANDS=/opt/payara/config/post-boot.asadmin
EXPOSE 8080 8181
