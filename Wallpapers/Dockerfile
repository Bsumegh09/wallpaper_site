# Stage 1: Build the project with Maven
FROM maven:3.8.3-openjdk-17 AS build
WORKDIR /app  # Set the working directory to /app
COPY . .     
RUN mvn clean package -DskipTests  # Run Maven package command to build the JAR

# Stage 2: Create a slim runtime image
FROM openjdk:17.0.1-jdk-slim
WORKDIR /opt/render/project/src  # Set the working directory for the runtime
COPY --from=build /app/target/Wallpapers-0.0.1-SNAPSHOT.jar demo.jar 

EXPOSE 7049  
ENTRYPOINT ["java", "-jar", "demo.jar"]  # Start the app using the JAR
