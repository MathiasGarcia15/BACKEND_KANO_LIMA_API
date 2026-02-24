# Stage 1: Build
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

# Copiar archivos necesarios
COPY pom.xml .
COPY src ./src

# Build sin tests
RUN mvn clean package -DskipTests -Dmaven.test.skip=true -B

# Stage 2: Run
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copiar el JAR desde build stage
COPY --from=build /app/target/AppCitas-*.jar app.jar

# Exponer puerto
EXPOSE 9090

# Inicio de la aplicación
ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT:-9090} -jar app.jar"]