FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml ./
COPY src ./src
RUN mvn -B -DskipTests package && cp target/rumocerto-*.jar /app/rumocerto.jar

FROM node:22-bookworm-slim AS node_runtime

FROM eclipse-temurin:21-jre-jammy
RUN apt-get update && apt-get install -y --no-install-recommends openssl ca-certificates \
    && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=node_runtime /usr/local/bin/node /usr/local/bin/node
COPY --from=build /app/rumocerto.jar ./
COPY freebase-mysql-connector.mjs iniciar-render.mjs ./
EXPOSE 8080
CMD ["node", "/app/iniciar-render.mjs"]
