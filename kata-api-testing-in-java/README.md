# Kata API Testing in Java

This project is a Java-based API test automation framework for the Restful Booker application. Cucumber scenarios and Rest-Assured step definitions cover authentication and the booking lifecycle.

## 1. Overview

Framework is built based on BDD approach using scenarios written in plain English, making it easier for non-technical members of the team to participate in product development.

- API URL - https://automationintesting.online/.
- Auth Swagger - https://automationintesting.online/auth/swagger-ui/index.html
- Booking Swagger - https://automationintesting.online/booking/swagger-ui/index.html


## 2. Technologies utilized

- Java 17 - programming language
- Maven 4.0.0 - build library
- Rest Assured 5.5.2 - API testing library
- JSON Schema Validator 5.5.5 - JSON validation util library
- Cucumber 7.22.2 - BDD framework
- JUnit Jupiter 5.12.2 - Test library
- JUnit Platform Suite 1.12.2 - Test discovery and test execution infrastructure
- Lombok 1.18.38 - Annotations to reduce default code
- GSON 2.11.0 - JSON manipulation library

## 3. Features Covered

The current scenarios exercise these endpoints:

### 1. auth-controller
- POST - Login, validate token, and logout

### 2. booking-controller
- POST - Create a booking
- GET - Retrieve booking by ID
- PUT - Update booking by ID
- DELETE - Delete booking by ID
- Positive and negative cases for invalid/non-existent IDs and invalid booking data

## 5. Setup guide

- Install Java 17 and Maven 4.0.0 or above.
- Clone the repository
- Open project in the IDE
- Let project build
- Reload Maven project if needed

## 6. Run configurations

Tests can be executed using different approaches:
### 1. TestRunner class
Using this class you can execute all existing tests 

![img_3.png](images/testRunnerScreenshot.png)

### 2. Feature files
In /src/test/resources there is a /features package which contains two other packages: 
- /negative package contains all negative tests which are supposed to verify how API reacts to incorrect behaviour. 
- /positive package contains all positive tests which are supposed to verify API behaviour under normal conditions, a.k.a. happy-path.

Both packages contain .feature files and inside of them you can see features and scenarios to execute a single test or a whole feature suite.

![img_2.png](images/featureFileScreenshot.png)

### 3. Maven command
If both previous options do not fit you, you can always rely on Maven commands:
- If you want to execute all tests just run "mvn clean test"
- If you want to execute a specific group of tests you can always add "-Dcucumber.filter.tags={}" option 

Available Cucumber filter tags:
- @Auth and @NoAuth - based on test requirements for authentication
- @Positive and @Negative - based on tests' purpose
- @InvalidID, @NonExistentID and @InvalidData - based on different types of negative tests
- @GetBookingById, @CreateBooking, @UpdateBookingById and @DeleteBookingById - based on endpoint
- @KnownIssue - tests that document currently observed API behavior; these are included in the default run

### !IMPORTANT!
Booking creation uses a generated room ID and future booking dates to avoid collisions with persisted test data. Scenarios that verify invalid inputs retain their supplied invalid values.

## 7. Reporting

Cucumber HTML report can be accessed at /target/cucumber-reports.html

## 8. Test scenarios

- Authentication: login, token validation, and logout
- Create booking: valid payload and field-validation cases
- Retrieve booking: valid, invalid, and non-existent IDs
- Update booking: valid payload, invalid IDs, invalid data, and blank-contact behavior
- Delete booking: valid, invalid, and non-existent IDs

The `@KnownIssue` update cases assert the service's currently observed acceptance of a blank email or phone during an update. They run with the regular suite so the behavior remains visible rather than being silently skipped.
