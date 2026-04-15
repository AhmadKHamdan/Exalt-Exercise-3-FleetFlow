# FleetFlow

A car rental management system built with Spring Boot. It connects a vehicle fleet gateway, a government license validation ministry, and a management consumer — all working together through REST APIs, SOAP, and Kafka.

---

## What It Does

FleetFlow lets you register cars and driver licenses, then create rental orders that tie a customer to a car. Before any rental is confirmed, the system automatically contacts a license validation service over SOAP to make sure the driver's license is real and not expired. Events about new and cancelled rentals are published to Kafka so other services can react.

---

## Architecture

The project is a multi-module Spring Boot application with three services:

**Ministry Service** — manages driver licenses and exposes a SOAP endpoint that other services can call to validate a license in real time.

**Gateway Service** — manages cars and rental orders. When a rental is created, it checks car availability, validates the license through the Ministry SOAP service, saves the order, and publishes a Kafka event.

**Management Service** — a Kafka consumer that listens for rental order events and processes them (currently logs them; can be extended).

All data is stored in Aerospike.

---

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Web Services (SOAP)
- Apache Kafka
- Aerospike
- JAXB (for SOAP XML binding)
- Lombok
- Jakarta Validation

---

## Prerequisites

Make sure you have the following running before starting the app:

- Java 17 or later
- Aerospike (default: localhost)
- Apache Kafka (default: localhost:9092)
- Maven

---

## Getting Started

Clone the repository:

```bash
git clone https://github.com/your-username/fleetflow.git
cd fleetflow
```

Configure your Aerospike host and namespace in the application.properties of each service:

```properties
aerospike.hosts=localhost
aerospike.port=3000
aerospike.namespace=test
```

Build and run each service. Start with the Ministry service first since the Gateway depends on it:

```bash
mvn spring-boot:run -pl ministry-service
mvn spring-boot:run -pl gateway-service
mvn spring-boot:run -pl management-service
```

---

## API Reference

### Licenses (Ministry Service — port 8080)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /licenses | Register a new driver license |
| GET | /licenses | Get all licenses |

Example request body for POST /licenses:

```json
{
  "licenseNumber": "LIC-001",
  "holderName": "Ahmad Khalil",
  "dateOfBirth": "1990-05-15",
  "nationalId": "123456789",
  "expiryDate": "2027-12-31"
}
```

---

### Cars (Gateway Service — port 8081)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /cars | Register a new car |
| GET | /cars | Get all cars |
| DELETE | /cars/{numberPlate} | Remove a car |

Example request body for POST /cars:

```json
{
  "numberPlate": "ABC-1234",
  "brand": "Toyota",
  "model": "Corolla"
}
```

---

### Rental Orders (Gateway Service — port 8081)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /rental-orders | Create a new rental order |
| GET | /rental-orders | Get all rental orders |
| GET | /rental-orders/{id} | Get a specific order |
| DELETE | /rental-orders/{id} | Cancel a rental order |

Example request body for POST /rental-orders:

```json
{
  "customerName": "Ahmad Khalil",
  "licenseNumber": "LIC-001",
  "carNumberPlate": "ABC-1234"
}
```

When a rental order is created:
- The car is checked to be available
- The license is validated via SOAP against the Ministry
- The car is marked as unavailable
- A Kafka event is published

When a rental order is deleted:
- The car is marked as available again
- A Kafka event is published

---

### SOAP Endpoint (Ministry Service)

The WSDL is available at: http://localhost:8080/ws/license-validation.wsdl

---

## Error Handling

The API returns standard HTTP status codes:

| Status | Meaning |
|--------|---------|
| 200 | Success |
| 204 | Deleted successfully |
| 400 | License validation failed |
| 404 | Resource not found |
| 409 | Duplicate entry or car not available |

---

## Project Structure

```
fleetflow/
├── common/               # Shared exceptions and Aerospike config
├── ministry-service/     # License management + SOAP server
├── gateway-service/      # Car and rental order management + Kafka producer
└── management-service/   # Kafka consumer for rental events
```
