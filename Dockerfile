# Build Image
FROM maven:3.8.3-openjdk-17-slim as build
WORKDIR /workspace/app

# Copy POM
COPY pom.xml pom.xml
COPY ./storage/pom.xml ./storage/pom.xml
COPY ./api/pom.xml ./api/pom.xml

# Copy Source
COPY storage/src storage/src
COPY api/src api/src

# Build Jar
RUN mvn clean install -DskipTests

# Final Image
FROM amazoncorretto:17
ARG DEPENDENCY=/workspace/app

# Copy build results
WORKDIR /app
COPY --from=build ${DEPENDENCY}/api/target/bravofit-api.jar .

# Expose Server Port
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "bravofit-api.jar"]
