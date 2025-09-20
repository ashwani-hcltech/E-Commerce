#Use a ligtweigt java image
FROM openjdk:17-jdk-slim

#Set working directory (optional but good practice)
WORKDIR /app

#Copy the built jar from target - folder into the container
COPY target/demo-0.0.1-SNAPSHOT.jar app.jar
# Expose the port your Spring Boot app uses
EXPOSE 8081
# Command to run the app
ENTRYPOINT ["java", "-jar", "app.jar"]