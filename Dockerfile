FROM eclipse-temurin:17-jdk AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN apt-get update && apt-get install -y maven && \
    mvn package -DskipTests -q && \
    mv target/pip-calculator-jar-with-dependencies.jar /app/app.jar

FROM eclipse-temurin:17-jre
RUN apt-get update && apt-get install -y libxrender1 libxtst6 libxi6 libfontconfig1 && \
    rm -rf /var/lib/apt/lists/*
COPY --from=builder /app/app.jar /app/app.jar
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
