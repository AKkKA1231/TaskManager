FROM eclipse-temurin:17-jdk AS build
WORKDIR /workspace
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -DskipTests dependency:go-offline
COPY src src
RUN ./mvnw -B clean package

FROM eclipse-temurin:17-jre
RUN useradd --system --uid 10001 taskmaster
WORKDIR /app
COPY --from=build /workspace/target/taskmaster-1.0.0.jar app.jar
RUN mkdir /app/uploads && chown -R taskmaster:taskmaster /app
USER taskmaster
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
