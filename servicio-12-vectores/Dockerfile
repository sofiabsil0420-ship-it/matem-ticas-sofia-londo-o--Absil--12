
# Etapa 1: Construcción del proyecto
FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /app

# Copiar configuración Maven
COPY pom.xml .

# Descargar dependencias
RUN mvn dependency:go-offline

# Copiar código fuente
COPY src ./src

# Construir aplicación
RUN mvn clean package -DskipTests

# Etapa 2: Ejecución
FROM eclipse-temurin:17-jre

WORKDIR /app

# Copiar archivo JAR
COPY --from=build /app/target/*.jar app.jar

# Puerto de Spring Boot
EXPOSE 8080

# Ejecutar aplicación
ENTRYPOINT ["java", "-jar", "app.jar"]
