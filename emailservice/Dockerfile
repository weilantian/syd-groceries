FROM gradle:7.6-jdk17 AS builder
WORKDIR /app

COPY . .
RUN gradle :emailservice:bootJar

FROM amazoncorretto:17-alpine-jdk

COPY --from=builder /app/emailservice/build/libs/*.jar emailservice.jar

ENV SPRING_PROFILES_ACTIVE=production

ENTRYPOINT ["java", "-jar", "emailservice.jar"]