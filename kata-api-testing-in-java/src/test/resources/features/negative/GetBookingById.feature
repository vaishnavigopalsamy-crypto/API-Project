@Auth @GetBookingById @Negative
Feature: Get booking by ID negative tests

  @InvalidID
  Scenario: User should get expected error messages when trying to get booking by ID using invalid ID
    Given user logged in as an admin
    And access token is valid
    When user sends GET request to get a booking by "invalid" ID
    Then response code should be 404
    And booking response should contain the error message "Not Found"

  @NonExistentID
  Scenario: User should get expected error messages when trying to get booking by ID using non-existent ID
    Given user logged in as an admin
    And access token is valid
    When user sends GET request to get a booking by "123456789" ID
    Then response code should be 404
    And booking response should contain the error message "Not Found"