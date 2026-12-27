@update_booking @booking_regression
Feature: Update Booking

  Scenario: Update an existing booking by ID
    Given User wants to do a booking with below booking details
      | firstname | lastname  | depositpaid | email              | phone         | checkin    | checkout   |
      | Initial   | TestGuest | true        | update@test.com    | 8424454515455 | 2027-03-10 | 2027-03-12 |
    When User sends a POST request to "CreateBookingAPI" with the booking details
    Then the response status code should be 201
    Given the booking is updated with below booking details
      | firstname | lastname  | depositpaid | email              | phone         | checkin    | checkout   |
      | Updated   | TestGuest | false       | update@test.com    | 8424454515455 | 2027-04-10 | 2027-04-12 |
    When User updates the created booking
    Then the response status code should be 200
    And the response should match the "CreateUpdateBookingSchema.json" json schema
    And the response should contain the updated booking details
