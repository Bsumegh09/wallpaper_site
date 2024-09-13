# Stage 1: Build the project
FROM maven:3.8.3-openjdk-17 AS build
WORKDIR /app  # Set the working directory for Maven build
COPY . .
RUN mvn clean package -DskipTests

# Stage 2: Run the application
FROM openjdk:17.0.1-jdk-slim
WORKDIR /opt/render/project/src  # Set the working directory for the runtime container
COPY --from=build /app/target/Wallpapers-0.0.1-SNAPSHOT.jar demo.jar

EXPOSE 7047
ENTRYPOINT ["java", "-jar", "demo.jar"]
