# ---------- 1. Build the React frontend ----------
FROM node:20-alpine AS frontend
WORKDIR /build
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# ---------- 2. Build the Spring Boot jar (React build is bundled into the jar) ----------
FROM maven:3.9-eclipse-temurin-17 AS backend
WORKDIR /build
COPY pom.xml .
COPY src ./src
COPY --from=frontend /build/dist ./src/main/resources/static
RUN mvn -B -q -DskipTests package

# ---------- 3. Small runtime image ----------
FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=backend /build/target/app.jar app.jar
USER app
ENV JAVA_OPTS="-XX:MaxRAMPercentage=70 -XX:+UseSerialGC -Xss512k"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
