# Stage 1: Build the project with Maven
FROM maven:3.8.3-openjdk-17 AS build
COPY . .
RUN mvn clean package-DskipTest
FROM openjdk:17.0.1-jdk-slim
COPY --from=build /target/demo-0.0.1-SNAPSHOT.jar demo.jar
EXPOSE 7047
ENTRYPOINT ["java","-jar","demo.jar"]/
