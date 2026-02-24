# Smart Job Alert Aggregator

A production-ready Java 17 Spring Boot backend that ingests job alert emails from IMAP, parses and filters job opportunities, stores unique records in MySQL, ranks opportunities, and sends Telegram notifications.

## Architecture

```text
com.jobtracker
├── config
├── controller
│   └── dto
├── exception
├── model
├── repository
├── scheduler
├── service
│   └── impl
└── util
    └── mapper
```

## Implemented Modules

1. **Email Reader Module**
    - Reads unread Gmail emails over IMAP.
    - Filters by subject containing `Job Alert` (case-insensitive).
    - Extracts sender/subject/body.
    - Marks processed matching emails as read.

2. **Job Parser Module**
    - Parses HTML body with Jsoup.
    - Extracts title, company, location, salary, and apply link via regex + anchor scanning.
    - Converts to `Job` entity.

3. **Filter Module**
    - Filters by configurable keywords/location/salary.
    - Computes ranking score.

4. **Database Module**
    - JPA entity `Job` mapped to `jobs` table.
    - Unique link constraint + repository duplicate checks.

5. **Telegram Notification Module**
    - Sends formatted messages through Telegram Bot API.
    - Handles API/network failures with logging.

6. **Scheduler Module**
    - Cron-based run every 30 minutes (`job-aggregation.cron`).
    - Workflow: Read → Parse → Filter → Save → Notify.

7. **REST APIs**
    - `GET /jobs`
    - `GET /jobs/unapplied`
    - `PUT /jobs/{id}/apply`

8. **Configuration Module**
    - `application.properties` driven config for Gmail, Telegram, DB, filter criteria, cron.

9. **Error Handling & Logging**
    - Global exception handler with clean HTTP responses.
    - SLF4J logging across all layers.

## SQL Schema

```sql
CREATE TABLE IF NOT EXISTS jobs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    company VARCHAR(255) NOT NULL,
    location VARCHAR(255) NOT NULL,
    link VARCHAR(1000) NOT NULL UNIQUE,
    received_time DATETIME NOT NULL,
    applied BOOLEAN NOT NULL DEFAULT FALSE,
    salary DECIMAL(12,2) NULL,
    ranking_score INT NOT NULL DEFAULT 0
);
```

File: `src/main/resources/sql/schema.sql`

## Setup

1. Install Java 17 and Maven.
2. Start MySQL and ensure DB user credentials match `application.properties`.
3. Generate Gmail app password for IMAP.
4. Create Telegram bot via BotFather and set bot token + chat id.
5. Update `src/main/resources/application.properties`.

## Run

```bash
mvn clean spring-boot:run
```

or:

```bash
mvn clean package
java -jar target/smart-job-alert-aggregator-1.0.0.jar
```

## Docker

```bash
docker build -t smart-job-alert-aggregator .
docker run -p 8080:8080 --name smart-job-alert-aggregator smart-job-alert-aggregator
```

## Sample Output

### Logs

```text
INFO  c.j.scheduler.JobAggregationScheduler - Starting scheduled job aggregation run
INFO  c.j.service.impl.DefaultJobAggregationService - Aggregation completed. fetched=5, saved=2, skipped=3
```

### Telegram Message

```text
🚀 New Job Alert
Title: Senior Java Backend Engineer
Company: Acme Labs
Location: Remote - India
Salary: 2500000
Score: 75/100
Apply: https://jobs.example.com/apply/abc123
```
