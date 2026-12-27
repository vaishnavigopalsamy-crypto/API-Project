@retrieve_booking @booking_regression
Feature: Retrieve Booking

  Scenario: Retrieve a booking by its ID
    Given User wants to do a booking with below booking details
      | firstname | lastname  | depositpaid | email                | phone         | checkin    | checkout   |
      | Retrieve  | TestGuest | true        | retrieve@test.com    | 8424454515455 | 2027-09-27 | 2027-09-30 |
    When User sends a POST request to "CreateBookingAPI" with the booking details
    Then the response status code should be 201
    When User retrieves the created booking by ID
    Then the response status code should be 200
    And the response should match the "RetrieveBookingFromBookingIdSchema.json" json schema
    And the retrieved booking should contain the requested details

  @noAuth
  Scenario: Retrieve the booking summary
    Given User wants to do a booking with below booking details
      | firstname | lastname  | depositpaid | email              | phone         | checkin    | checkout   |
      | Summary   | TestGuest | true        | summary@test.com   | 8424454515455 | 2027-06-10 | 2027-06-12 |
    When User sends a POST request to "CreateBookingAPI" with the booking details
    Then the response status code should be 201
    When User retrieves the booking summary
    Then the response status code should be 200
    And the response should match the "RetrieveBookingSummary.json" json schema
