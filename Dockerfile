FROM node:22-bookworm-slim AS frontend
WORKDIR /app
COPY task-management-frontend/package.json task-management-frontend/package-lock.json ./
RUN npm ci
COPY task-management-frontend/ ./
RUN VITE_API_URL=/ npm run build

FROM eclipse-temurin:25-jdk-noble AS backend
WORKDIR /app
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY src/ src/
COPY --from=frontend /app/dist/ src/main/resources/static/
RUN ./mvnw --batch-mode --no-transfer-progress -DskipTests package

FROM eclipse-temurin:25-jre-noble
WORKDIR /app
COPY --from=backend /app/target/Task-Management-System-*.jar /app/app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
