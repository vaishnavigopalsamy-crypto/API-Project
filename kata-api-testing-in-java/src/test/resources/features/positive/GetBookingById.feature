@Auth @GetBookingById @Positive
Feature: Get booking by ID positive tests

  Scenario: User should be able to get a booking using valid ID
    Given user enters booking details
      | firstName | lastName  | depositPaid | email                           | phone           | checkIn    | checkOut   | roomId |
      | Tripp     | Phelipeau | true        | tphelipeau0@constantcontact.com | +1-500-673-1886 | 2027-08-28 | 2027-09-04 | 432    |
    When user sends POST request to create a booking
    Then response code should be 201
    And booking response should match the "BookingSchema" json scheme
    And booking response data should match data given by user
    When user logged in as an admin
    And access token is valid
    And user sends GET request to get a booking by saved ID
    Then response code should be 200
    And booking response should match the "BookingSchema" json scheme
    And booking response data should match data given by user