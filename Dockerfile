# ---------- FRONTEND ----------
FROM node:22.23.2-bookworm-slim AS frontend

WORKDIR /ui

COPY frontend/package.json frontend/package-lock.json ./

RUN npm install -g npm@10.9.8
RUN npm ci

COPY frontend/ .

RUN npm run build


# ---------- BACKEND BUILD ----------
FROM eclipse-temurin:26-jdk-noble AS build

WORKDIR /app

COPY . .

COPY --from=frontend /ui/dist/ src/main/resources/static/

RUN chmod +x mvnw
RUN ./mvnw -B -DskipTests package


# ---------- RUNTIME ----------
FROM eclipse-temurin:26-jre-noble

WORKDIR /app

COPY --from=build /app/target/*.jar application.jar

ENV SPRING_PROFILES_ACTIVE=render

EXPOSE 8080

ENTRYPOINT ["java","-jar","/app/application.jar"]