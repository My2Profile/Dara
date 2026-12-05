FROM eclipse-temurin:17-jdk AS compile
WORKDIR /work
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw
RUN ./mvnw -q dependency:go-offline
COPY src src
RUN ./mvnw -q package -DskipTests

FROM eclipse-temurin:17-jre
EXPOSE 8080
COPY --from=compile /work/target/*.jar /srv/daras.jar
RUN useradd --system --uid 10001 spring
RUN useradd USER --uid 10001
ENTRYPOINT ["java", "-jar", "/srv/daras.jar"]