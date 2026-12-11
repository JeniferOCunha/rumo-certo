FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml ./
COPY src ./src
RUN mvn -B -DskipTests package && cp target/rumocerto-*.jar /app/rumocerto.jar

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /app/rumocerto.jar ./
EXPOSE 8080
CMD ["java", "-jar", "/app/rumocerto.jar"]
