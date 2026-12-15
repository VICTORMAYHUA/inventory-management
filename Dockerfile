# ---------- Etapa 1: compilar el WAR con Maven ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

# Primero solo el pom: Docker reutiliza la capa de dependencias si el pom no cambia
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q package -DskipTests

# ---------- Etapa 2: ejecutar en Apache Tomcat 10.1 (Jakarta EE 10) ----------
FROM tomcat:10.1-jre21-temurin

# Se eliminan las aplicaciones de ejemplo de Tomcat por seguridad
RUN rm -rf /usr/local/tomcat/webapps/* /usr/local/tomcat/webapps.dist

# ROOT.war hace que la aplicación responda en la raíz: http://localhost:8080/
COPY --from=build /workspace/target/inventory-management.war /usr/local/tomcat/webapps/ROOT.war

# Tomcat se ejecuta con un usuario sin privilegios
RUN groupadd --system tomcatgroup \
    && useradd --system --gid tomcatgroup --home-dir /usr/local/tomcat tomcatuser \
    && chown -R tomcatuser:tomcatgroup /usr/local/tomcat
USER tomcatuser

ENV CATALINA_OPTS="-XX:MaxRAMPercentage=75.0 -Dfile.encoding=UTF-8 -Duser.timezone=America/Lima"

EXPOSE 8080
CMD ["catalina.sh", "run"]
