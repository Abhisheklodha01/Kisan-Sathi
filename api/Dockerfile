FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY . .

RUN mvn clean package -pl kisansathi-app -am -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/kisansathi-app/target/kisansathi-app-1.0-SNAPSHOT.jar app.jar

ENTRYPOINT ["java","-jar","app.jar"]