FROM gradle:7.6-jdk17 AS builder
WORKDIR /app

COPY . .
RUN gradle :shop:bootJar

FROM amazoncorretto:17-alpine-jdk

COPY --from=builder /app/shop/build/libs/*.jar shop.jar

ENV SPRING_PROFILES_ACTIVE=production

ENTRYPOINT ["java", "-jar", "shop.jar"]