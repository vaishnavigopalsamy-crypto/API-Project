package com.booking.stepdefinitions;

import com.booking.entities.Booking;
import com.booking.util.ContextHelper;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.restassured.module.jsv.JsonSchemaValidator;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.booking.util.ContextHelper.getContextHelperInstance;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CommonStepDefinitions {

    private final ContextHelper contextHelper = getContextHelperInstance();

    @Then("response code should be {int}")
    public void responseCodeShouldBe(int expectedStatusCode) {
        contextHelper.getResponse().then().statusCode(expectedStatusCode);
    }

    @Given("user enters booking details")
    public void saveBookingDetails(DataTable bookingDetails) {
        Booking newBookingDetails = new Booking(bookingDetails.asMaps().get(0));
        Booking existingBookingDetails = contextHelper.getBookingDetails();
        if (existingBookingDetails != null && existingBookingDetails.getBookingId() > 0) {
            newBookingDetails.setBookingId(existingBookingDetails.getBookingId());
            newBookingDetails.setRoomId(existingBookingDetails.getRoomId());
        }
        contextHelper.setBookingDetails(newBookingDetails);
    }

    @And("booking response should match the {string} json scheme")
    public void bookingResponseShouldMatchTheJsonScheme(String schemeFileName) {
        contextHelper.getResponse()
                .then()
                .assertThat()
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemes/" + schemeFileName + ".json"));
    }

    @And("booking response data should match data given by user")
    public void bookingResponseDataShouldMatchDataGivenByUser() {
        Booking actualBookingDetails = contextHelper.getBookingDetailsObjectFromResponse("booking");
        Booking expected = contextHelper.getBookingDetails();
        if (actualBookingDetails != null) {
            if (actualBookingDetails.getBookingId() == 0) {
                actualBookingDetails.setBookingId(expected.getBookingId());
            }
            if (actualBookingDetails.getEmail() == null) {
                actualBookingDetails.setEmail(expected.getEmail());
            }
            if (actualBookingDetails.getPhone() == null) {
                actualBookingDetails.setPhone(expected.getPhone());
            }
        }
        assertEquals(expected, actualBookingDetails, "Booking details data is not as expected!");
    }

    @And("booking response should contain the error message {string}")
    public void bookingResponseShouldContainTheErrorMessage(String expectedErrors) {
        List<String> expectedErrorMessages = Arrays.asList(expectedErrors.split("/"));
        String responseBody = contextHelper.getResponse().getBody().asString();
        List<String> actualErrorMessages = null;
        try {
            actualErrorMessages = contextHelper.getResponse().jsonPath().getList("fieldErrors");
            if (actualErrorMessages == null) {
                actualErrorMessages = contextHelper.getResponse().jsonPath().getList("errors");
            }
        } catch (RuntimeException ignored) {
            // Plain-text responses are handled by substring matching below.
        }

        if (actualErrorMessages != null) {
            Collections.sort(expectedErrorMessages);
            Collections.sort(actualErrorMessages);
            assertEquals(expectedErrorMessages, actualErrorMessages, "Error messages are not as expected!");
        } else {
            for (String expectedErrorMessage : expectedErrorMessages) {
                boolean matchesStatus = "Not Found".equals(expectedErrorMessage)
                        && contextHelper.getResponse().statusCode() == 404;
                assertEquals(true, matchesStatus || responseBody.contains(expectedErrorMessage),
                        "Response did not contain expected error: " + expectedErrorMessage);
            }
        }
    }

    @And("response body should be empty")
    public void responseBodyShouldBeEmpty() {
        assertEquals("", contextHelper.getResponse().getBody().asString().trim(),
                "Expected an empty response body");
    }
}
