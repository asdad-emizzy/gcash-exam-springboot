# GCash Exam Spring Boot API

Spring Boot 3.3.x API scaffold using Gradle (Java 21) with Web, Actuator, Validation, JPA, and Postgres support. Includes Dockerfile and docker-compose for local development.

## Prerequisites
- Java 21
- Gradle wrapper (included)
- Docker (for containerized run)

## Build and test
- Run `./gradlew clean test`
- Build the jar: `./gradlew clean bootJar`

## Run locally (without Docker)
- Default datasource is in-memory H2; no setup needed
- To use Postgres, set env vars `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`
- Run the app: `./gradlew bootRun`
- API listens on http://localhost:8080

## Run with Docker Compose
- Build and start services: `docker-compose up --build`
- App: http://localhost:8080
- Postgres: localhost:5432 (user/password/db: gcash/gcash/gcashdb)

## Configuration
Database settings are in [src/main/resources/application.properties](src/main/resources/application.properties) and can be overridden with environment variables.

## Health
Actuator endpoints are available under `/actuator` when the app is running.

## Problem Exam

Java
Objective
Create a Spring Boot application that provides an API as described below. The application
should be clean, well designed, and maintainable.

Instructions
Create an API that will calculate the cost of delivery of a parcel based on weight and volume
(volume = height * width * length). The API should accept the following:
1. Weight (kg)
2. Height (cm)
3. Width (cm)
4. Length (cm)

The rules for calculating the cost of delivery are in order of priority:

Priority | Rule Name | Condition | Cost

1 (Highest) | Reject | Weight exceeds 50kg | N/A
2 | Heavy Parcel | Weight exceeds 10kg | PHP 20 × Weight (kg)
3 | Small Parcel | Volume is less than 1500 cm³ | PHP 0.03 × Volume
4 | Medium Parcel | Volume is less than 2500 cm³ | PHP 0.04 × Volume
5 (Lowest) | Large Parcel | — | PHP 0.05 × Volume
As the market tends to fluctuate in terms of pricing, the rules needs to be as flexible as possible.

Your API should also accept a voucher code that can be used to provide discounts to the customer. To get the discount details of the submitted voucher code, you will need to integrate with the voucher service maintained by another team. You may check their Voucher API definition here. This also includes the details of the mock server that they have provided for your testing.                                                                                                                                                                                        
https://app.swaggerhub.com/apis/mynt-iat/mynt-programming-exams/1.1.0

## API
- Endpoint: `POST /api/parcel/quote`
- Request body:

```json
{
	"weightKg": 12.5,
	"heightCm": 10,
	"widthCm": 20,
	"lengthCm": 30,
	"voucherCode": "MYNT10"
}
```

- Response:

```json
{
	"ruleApplied": "Heavy Parcel",
	"baseCost": 250.00,
	"discountAmount": 25.00,
	"totalCost": 225.00,
	"voucher": {
		"code": "MYNT10",
		"discountRate": 0.10,
		"expiry": "2026-12-31",
		"applied": true
	}
}
```

## Pricing rules (priority order)
1. Reject: weight > 50kg → 400 Bad Request
2. Heavy Parcel: weight > 10kg → PHP 20 × weight (kg)
3. Small Parcel: volume < 1500 cm³ → PHP 0.03 × volume
4. Medium Parcel: volume < 2500 cm³ → PHP 0.04 × volume
5. Large Parcel: everything else → PHP 0.05 × volume

## Voucher integration
- Base URL (default mock): `voucher.api.base-url=https://mynt-exam.mocklab.io`
- Endpoint called: `GET /voucher/{voucherCode}` → expects a payload containing `code`, `discount` (percentage), and `expiry`.
- Discounts greater than 1 are treated as percentages (e.g., 10 → 0.10). Expired vouchers are ignored.

## Tests
- Run unit tests: `./gradlew test`