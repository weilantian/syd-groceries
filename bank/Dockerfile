FROM gradle:7.6-jdk17 AS builder
WORKDIR /app

COPY . .
RUN gradle :bank:bootJar

FROM amazoncorretto:17-alpine-jdk

COPY --from=builder /app/bank/build/libs/*.jar bank.jar

ENV SPRING_PROFILES_ACTIVE=production

ENTRYPOINT ["java", "-jar", "bank.jar"]