# Daras

Spring Boot 4.1 / Java 17 / PostgreSQL / JWT. Backend in this folder.

> **Branch note:** this `README.md` and the Kafka code were added on a *reference* branch
> (`claude/laughing-planck-tervh1`) as a worked example. They are not part of `master`.

## Start PostgreSQL and Kafka locally

```powershell
docker compose up -d postgres kafka
docker compose ps
```

Kafka runs as a single KRaft node (`apache/kafka:4.2.1`) on `localhost:9092`.
Flyway creates the schema (V1-V4) on the first start.

## Run the application

```powershell
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/Dara"   # optional, this is the default
.\mvnw.cmd spring-boot:run
```

Useful environment variables: `SPRING_DATASOURCE_URL`, `DB_PASSWORD`, `EXTERNAL_BASE_URL`,
`KAFKA_BOOTSTRAP_SERVERS` (default `localhost:9092`).

## Kafka demo: users.registered

`POST /api/auth/register` saves the user and publishes `UserRegisteredEvent` (key = user id) to
`users.registered` (3 partitions). The listener (group `audit-service`) records the `eventId` in
`processed_events` and writes an audit log row.

```powershell
# normal event
curl.exe -X POST http://localhost:8080/api/auth/register -H "Content-Type: application/json" -d "{\"email\":\"demo@example.com\",\"password\":\"StrongPassword123\"}"

# poison message: the listener throws -> 2 retries -> users.registered.DLT
curl.exe -X POST http://localhost:8080/api/auth/register -H "Content-Type: application/json" -d "{\"email\":\"poison-demo@example.com\",\"password\":\"StrongPassword123\"}"
```

Inspect Kafka (scripts live in `/opt/kafka/bin` inside the container):

```powershell
# messages with key and partition
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic users.registered --from-beginning --formatter-property print.key=true --formatter-property print.partition=true

# dead-letter topic (with exception headers)
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic users.registered.DLT --from-beginning --formatter-property print.headers=true

# the consumer group's offsets and lag
docker compose exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group audit-service
```

Duplicate delivery (idempotent consumer): produce the same `eventId` twice by hand; the second
is logged as `Duplicate event ... skipped` and only one `processed_events` row exists.

## Known limitation

The event is published right after the user is saved. If the application crashes between the two
steps, or Kafka is down (the send gives up after 3 s), the event is lost. The complete fix is a
transactional outbox.
