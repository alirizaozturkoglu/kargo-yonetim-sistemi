
FROM eclipse-temurin:17-jdk-jammy AS build
WORKDIR /app
COPY . /app

RUN javac -encoding UTF-8 src/kargo/*.java -d bin


FROM eclipse-temurin:17-jdk-jammy
WORKDIR /app

COPY --from=build /app/bin /app/bin


WORKDIR /app/bin
CMD ["java", "kargo.Main"]