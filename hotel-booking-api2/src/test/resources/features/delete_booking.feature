@delete_booking @booking_regression
Feature: Delete Booking

  Scenario: Delete an existing booking by ID
    Given User wants to do a booking with below booking details
      | firstname | lastname  | depositpaid | email             | phone         | checkin    | checkout   |
      | Delete    | TestGuest | true        | delete@test.com   | 8424454515455 | 2027-05-10 | 2027-05-12 |
    When User sends a POST request to "CreateBookingAPI" with the booking details
    Then the response status code should be 201
    When User deletes the created booking
    Then the response status code should be 202
    And the delete response body should be empty
    When User retrieves the created booking by ID
    Then the response status code should be 404
