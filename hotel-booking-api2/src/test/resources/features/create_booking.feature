@booking_regression @create_booking @noAuth
Feature: Create Booking

  Scenario: User should be able to create booking with valid details
    Given User wants to do a booking with below booking details
      | firstname | lastname  | depositpaid | email            | phone         | checkin    | checkout   |
      | TestFName | TestLName | true        | michael@test.com | 8424454515455 | 2025-09-27 | 2025-09-30 |
    When User sends a POST request to "CreateBookingAPI" with the booking details
    Then the response status code should be 201
    And the response should match the "CreateUpdateBookingSchema.json" json schema
    And the response should contain the created booking details

  @negative @validation
  Scenario Outline: Invalid booking fields are rejected
    Given User wants to do a booking with below booking details
      | firstname   | lastname   | depositpaid | email   | phone   | roomid   | checkin   | checkout   |
      | <firstname> | <lastname> | <deposit>   | <email> | <phone> | <roomid> | <checkin> | <checkout> |
    When User sends a POST request to "CreateBookingAPI" with the booking details
    Then the response status code should be <status>
    And the response body should contain "<expectedField>"

    Examples:
      | firstname                               | lastname                                           | deposit | email            | phone      | roomid | checkin    | checkout   | status | expectedField |
      |                                         | TestLName                                          | true    | michael@test.com | 9999999999 | AUTO   | 2025-09-27 | 2025-09-30 | 400    | firstname     |
      | TestFName                               |                                                    | true    | michael@test.com | 9999999999 | AUTO   | 2025-09-27 | 2025-09-30 | 400    | lastname      |
      | NULL                                    | TestLName                                          | true    | michael@test.com | 9999999999 | AUTO   | 2025-09-27 | 2025-09-30 | 400    | firstname     |
      | TestFName                               | NULL                                               | true    | michael@test.com | 9999999999 | AUTO   | 2025-09-27 | 2025-09-30 | 400    | lastname      |
      | ab                                      | TestLName                                          | true    | michael@test.com | 9999999999 | AUTO   | 2025-09-27 | 2025-09-30 | 400    | firstname     |
      | aVeryLongFirstNameThatExceedsMaximumLen | TestLName                                          | true    | michael@test.com | 9999999999 | AUTO   | 2025-09-27 | 2025-09-30 | 400    | firstname     |
      | TestFName                               | ab                                                 | true    | michael@test.com | 9999999999 | AUTO   | 2025-09-27 | 2025-09-30 | 400    | lastname      |
      | TestFName                               | aVeryLongLastNameThatWillExceedThirtyCharactersXYZ | true   | michael@test.com | 9999999999 | AUTO   | 2025-09-27 | 2025-09-30 | 400    | lastname      |
      | TestFName                               | TestLName                                          | yes     | michael@test.com | 9999999999 | AUTO   | 2025-09-27 | 2025-09-30 | 400    | Bad Request   |
      | TestFName                               | TestLName                                          | 123     | michael@test.com | 9999999999 | AUTO   | 2025-09-27 | 2025-09-30 | 400    | Bad Request   |
      | TestFName                               | TestLName                                          | true    | not-an-email     | 9999999999 | AUTO   | 2025-09-27 | 2025-09-30 | 400    | email         |
      | TestFName                               | TestLName                                          | true    | test@.com        | 9999999999 | AUTO   | 2025-09-27 | 2025-09-30 | 400    | email         |
      | TestFName                               | TestLName                                          | true    | michael@test.com | 9999999999 | AUTO   | 27-09-2025 | 30-09-2025 | 400    | Bad Request   |
      | TestFName                               | TestLName                                          | true    | michael@test.com | 9999999999 | AUTO   | 2025/09/27 | 2025/09/30 | 400    | Bad Request   |
      | TestFName                               | TestLName                                          | true    | michael@test.com | 9999999999 | AUTO   | 0000-00-00 | 0000-00-00 | 400    | Bad Request   |
      | TestFName                               | TestLName                                          | true    | michael@test.com | 9999999999 | 0      | 2025-09-27 | 2025-09-30 | 400    | roomid        |
      | TestFName                               | TestLName                                          | true    | michael@test.com | 9999999999 | -1     | 2025-09-27 | 2025-09-30 | 400    | roomid        |
      | TestFName                               | TestLName                                          | true    | michael@test.com | 9999999999 | AUTO   | NULL       | 2025-09-30 | 400    | checkin       |
      | TestFName                               | TestLName                                          | true    | michael@test.com | 9999999999 | AUTO   | 2025-09-27 | NULL       | 400    | checkout      |

  Scenario: Checkout cannot be earlier than checkin
    Given User wants to do a booking with below booking details
      | firstname | lastname  | depositpaid | email            | phone         | checkin    | checkout   |
      | TestFName | TestLName | true        | michael@test.com | 8424454515455 | 2025-09-27 | 2025-09-26 |
    When User sends a POST request to "CreateBookingAPI" with the booking details
    Then the response status code should be 409
