# pacs008-validator

A Java 25 / Spring Boot service that validates, screens and transforms
**ISO 20022 pacs.008** (FI-to-FI customer credit transfer) payment messages,
the format used for cross-border payments on the Swift network since November 2025.

## Features

| Endpoint | What it does |
|---|---|
| `POST /payments/validate` | Parses a pacs.008 message and checks business rules: UETR (UUID v4), BIC format (8/11 chars), ISO currency code, positive amount, mandatory party names. Returns all errors in one response. |
| `POST /payments/screen` | Screens debtor and creditor names against a sanctions list. Names are normalized (case, punctuation, company suffixes such as LTD/LLC) and compared with Levenshtein-based fuzzy matching (threshold 0.85). Returns `CLEAR` or `HIT` with match details. |
| `POST /payments/transform` | Converts pacs.008 into an internal payment format using XSLT. |

## Design notes

- **Security:** XML parsing blocks DOCTYPE declarations and external entities to prevent XXE attacks (covered by a unit test).
- **Money handling:** amounts use `BigDecimal`, never floating point.
- **Resilience:** malformed rows in the sanctions list are skipped instead of stopping screening.
- **Performance:** the XSLT stylesheet is compiled once at startup (`Templates`) and reused.

## Tech stack

Java 25 · Spring Boot 4 · JUnit 5 / AssertJ · XML / XPath / XSLT · Maven · Jenkins · Bash

## Run locally

```bash
./mvnw spring-boot:run
```

```bash
curl -X POST http://localhost:8080/payments/validate \
  -H "Content-Type: application/xml" \
  --data-binary @src/main/resources/samples/pacs008-valid.xml
```

Sample messages are in `src/main/resources/samples/` (valid, invalid, sanctions hit).

## Tests

12 JUnit 5 / AssertJ tests cover validation rules, sanctions matching (exact, suffix and misspelled names), parsing, and XXE attack rejection.

```bash
./mvnw test
```

## CI/CD

`Jenkinsfile` defines a pipeline: checkout → build → test (JUnit report) → package and archive.
`run.sh` builds, tests and starts the service on a Linux server.

## Roadmap

- Consume messages from IBM MQ / ActiveMQ (JMS)
- Store validation and screening results in PostgreSQL
- Docker image and health/metrics endpoints

> Sanctions list entries are fictional sample data for demonstration only.
