# API Testing Projects

This repository contains two Java API automation projects:

- [`kata-api-testing-in-java`](kata-api-testing-in-java/README.md) - Cucumber and Rest-Assured tests for the Restful Booker API.
- [`hotel-booking-api2`](hotel-booking-api2/README.md) - Cucumber and Rest-Assured booking API test framework.

## Prerequisites

- Java 17 or later
- Maven 3.9 or later

## Run a project

Run each project from its own directory:

```bash
cd kata-api-testing-in-java
mvn clean test
```

```bash
cd hotel-booking-api2
mvn clean test
```

Each project writes its Cucumber reports under its own `target/` directory after tests run.
