# Build con Maven y JDK 21
FROM maven:3.9.8-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline

COPY src ./src
RUN mvn -q -DskipTests package

# Runtime JRE 21
FROM eclipse-temurin:21-jre
WORKDIR /app

# Instalamos curl SOLO aquí porque el HEALTHCHECK se ejecuta en este contenedor
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

EXPOSE 8080
ENV JAVA_OPTS=""

COPY --from=build /app/target/*.jar app.jar

ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar app.jar"]
