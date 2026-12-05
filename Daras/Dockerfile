FROM openjdk:17-jdk-alpine
COPY target/Daras-0.0.1-SNAPSHOT.jar Daras-0.0.1-SNAPSHOT.jar
EXPOSE 8080

RUN apk add --no-cache curl
HEALTHCHECK --interval=30s --timeout=5s --retries=3 --start-period=40s \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["java","-jar","/Daras-0.0.1-SNAPSHOT.jar"]