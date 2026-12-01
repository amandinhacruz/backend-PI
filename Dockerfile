
FROM eclipse-temurin:21-jdk AS build

WORKDIR /workspace/app

COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY src src

RUN chmod +x ./mvnw

RUN ./mvnw install -DskipTests

RUN mkdir -p target/dependency && \
    (cd target/dependency; jar -xf ../*.jar)

RUN find target/dependency/BOOT-INF/classes -name "ProjetoPiApplication.class"

FROM eclipse-temurin:21-jdk

WORKDIR /app

VOLUME /tmp

ENV SPRING_PROFILES_ACTIVE=prod

EXPOSE 10000

ARG DEPENDENCY=/workspace/app/target/dependency

COPY --from=build ${DEPENDENCY}/BOOT-INF/lib /app/lib
COPY --from=build ${DEPENDENCY}/META-INF /app/META-INF
COPY --from=build ${DEPENDENCY}/BOOT-INF/classes /app

ENTRYPOINT ["java", "-cp", "/app:/app/lib/*", "com.projeto_pi.Projeto.PI.ProjetoPiApplication"]