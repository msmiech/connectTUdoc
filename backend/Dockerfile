FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn --batch-mode --quiet dependency:go-offline
COPY src src
# The tests need Docker themselves, so CI runs them
RUN mvn --batch-mode --quiet package -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system app && mkdir attachments && chown app attachments
COPY --from=build /build/target/Backend.jar .
USER app
EXPOSE 8443
CMD ["java", "-jar", "Backend.jar"]
