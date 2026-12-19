FROM eclipse-temurin:21-jdk-alpine AS derleme
WORKDIR /app
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN ./mvnw -B dependency:go-offline
COPY src ./src
RUN ./mvnw -B package -DskipTests


FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S kargo && adduser -S kargo -G kargo \
    && mkdir -p data logs && chown -R kargo:kargo /app
COPY --from=derleme /app/target/kargo-backend-*.jar app.jar
USER kargo
ENV KARGO_SUNUCU_ADRESI=0.0.0.0
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]