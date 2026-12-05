FROM eclipse-temurin:17-jdk AS compile
WORKDIR /Daras/src/main/java/kz/ruzgaliyev/Daras
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN ./mvnw -q dependency:go-offline
COPY src src
RUN ./mvnw -q package -DskipTests

FROM eclipse-temurin:17-jre
COPY --from=compile /work/target/*.jar /srv/parcel.jar
ENTRYPOINT ["java", "-jar", "/srv/parcel.jar"]