# Stage 1: Build the project with Maven
FROM maven:3.8.3-openjdk-17 AS build
WORKDIR /app  # Set the working directory for the build process
COPY pom.xml .  
RUN mvn dependency:go-offline  # Download dependencies so future builds are faster

COPY src ./src  
RUN mvn clean package -DskipTests  # Build the JAR

# Stage 2: Create a slim runtime image
FROM openjdk:17.0.1-jdk-slim
WORKDIR /opt/render/project/src  # Set the working directory for running the application
COPY --from=build /app/target/Wallpapers-0.0.1-SNAPSHOT.jar demo.jar  

EXPOSE 7049  
ENTRYPOINT ["java", "-jar", "demo.jar"]  # Run the JAR file
