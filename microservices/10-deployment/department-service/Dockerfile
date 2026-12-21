# Stage 1 builds the jar, so the computer needs Docker, but neither Java nor Maven.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY pom.xml .
COPY src src
# The cache keeps the downloaded libraries between builds. "locked": five builds share it, one at a time.
RUN --mount=type=cache,target=/root/.m2,sharing=locked mvn -q -B package
# Unpacks the jar into our own code and the libraries. It starts faster that way.
RUN java -Djarmode=tools -jar target/*.jar extract --destination app

# Stage 2 is the image that runs: only Java and our program, no source code and no build tools.
# The libraries rarely change, so they are a layer of their own: an update only moves the small jar.
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/app/lib lib
COPY --from=build /build/app/*.jar app.jar
USER 1000
EXPOSE 8082
# Java sees every processor of the computer, not the share of this pod. Five services with twelve helper
# threads each would block each other, so we tell Java to plan for two.
ENTRYPOINT ["java", "-XX:ActiveProcessorCount=2", "-XX:MaxRAMPercentage=60", "-jar", "app.jar"]
