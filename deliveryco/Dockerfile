FROM gradle:7.6-jdk17 AS builder
WORKDIR /app

COPY . .
RUN gradle :deliveryco:bootJar

FROM amazoncorretto:17-alpine-jdk

COPY --from=builder /app/deliveryco/build/libs/*.jar deliveryco.jar

ENV SPRING_PROFILES_ACTIVE=production

ENTRYPOINT ["java", "-jar", "deliveryco.jar"]