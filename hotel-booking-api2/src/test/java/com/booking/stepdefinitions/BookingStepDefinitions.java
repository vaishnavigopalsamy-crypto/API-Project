package com.booking.stepdefinitions;

import com.booking.model.Booking;
import com.utils.BookingFactory;
import com.utils.TestContext;
import com.utils.Resources;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.Assertions;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static io.restassured.RestAssured.given;

public class BookingStepDefinitions {
    private final TestContext context;
    private Booking requestBody;
    private Response response;

    public BookingStepDefinitions(TestContext context) { this.context = context; }

    private static int newRoomId() {
        return ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE);
    }

    @Given("User wants to do a booking with below booking details")
    public void prepareBooking(DataTable bookingDetails) {
        for (Map<String,String> row : bookingDetails.asMaps(String.class,String.class)) {
            int roomId = newRoomId();
            requestBody = com.utils.BookingFactory.fromMap(row, roomId);
            row.forEach((k,v) -> context.setSessionContext(k, v));
            context.setSessionContext("roomid", String.valueOf(requestBody.getRoomid()));
        }
    }

    @Given("User wants to do a booking with below booking details to check error responses")
    public void prepareBookingForError(DataTable bookingDetails) {
        for (Map<String,String> row : bookingDetails.asMaps(String.class,String.class)) {
            row.forEach((k,v) -> context.setSessionContext(k, v));
            int roomId = newRoomId();
            requestBody = BookingFactory.fromMap(row, roomId);
            context.setSessionContext("roomid", String.valueOf(requestBody.getRoomid()));
        }
    }

    @Given("the booking is updated with below booking details")
    public void prepareBookingUpdate(DataTable bookingDetails) {
        for (Map<String,String> row : bookingDetails.asMaps(String.class,String.class)) {
            int roomId = Integer.parseInt(context.getSessionContext("roomid"));
            requestBody = BookingFactory.fromMap(row, roomId);
            requestBody.setBookingid(Integer.parseInt(context.getSessionContext("bookingid")));
            row.forEach((k,v) -> context.setSessionContext(k, v));
        }
    }

    @When("User sends a POST request to {string} with the booking details")
    public void sendPost(String endpoint) {
        Resources res = Resources.valueOf(endpoint);
        // Print the request body for debugging using Jackson
        try {
            ObjectMapper mapper = new ObjectMapper();
            String json = mapper.writeValueAsString(requestBody);
            System.out.println("Request Body: " + json);
        } catch (Exception e) {
            System.out.println("Failed to serialize request body: " + e.getMessage());
        }
        Object body = requestBody;
        String depositPaid = context.getSessionContext("depositpaid");
        if (!"true".equalsIgnoreCase(depositPaid) && !"false".equalsIgnoreCase(depositPaid)) {
            ObjectMapper mapper = new ObjectMapper();
            ObjectNode invalidRequest = mapper.valueToTree(requestBody);
            invalidRequest.put("depositpaid", depositPaid);
            body = invalidRequest;
        }
        response = given()
                .spec(context.postPutRequestSpec)
                .body(body)
                .when()
                .post(res.getResource());
        context.setResponse(response);
        if (response.getStatusCode() == 201) {
            String bookingId = response.jsonPath().getString("bookingid");
            Assertions.assertNotNull(bookingId, "Create response did not contain bookingid");
            context.setSessionContext("bookingid", bookingId);
        }
    }

    @When("User retrieves the created booking by ID")
    public void retrieveCreatedBooking() {
        String endpoint = Resources.RetrieveBookingByIdAPI.getResource()
                .formatted(context.getSessionContext("bookingid"));
        response = given()
                .spec(context.requestSpec)
                .when()
                .get(endpoint);
        context.setResponse(response);
    }

    @When("User retrieves the booking summary")
    public void retrieveBookingSummary() {
        String endpoint = Resources.RetrieveBookingSummaryAPI.getResource()
                .formatted(context.getSessionContext("roomid"));
        response = given()
                .spec(context.requestSpec)
                .when()
                .get(endpoint);
        context.setResponse(response);
    }

    @When("User updates the created booking")
    public void updateCreatedBooking() {
        String endpoint = Resources.UpdateBookingAPI.getResource()
                .formatted(context.getSessionContext("bookingid"));
        response = given()
                .spec(context.requestSpec)
                .body(requestBody)
                .when()
                .put(endpoint);
        context.setResponse(response);
    }

    @When("User deletes the created booking")
    public void deleteCreatedBooking() {
        String endpoint = Resources.DeleteBookingAPI.getResource()
                .formatted(context.getSessionContext("bookingid"));
        response = given()
                .spec(context.requestSpec)
                .when()
                .delete(endpoint);
        context.setResponse(response);
    }

    @Then("the response status code should be {int}")
    public void verifyStatus(int statusCode) {
        System.out.println(response);
        Assertions.assertEquals(statusCode, response.getStatusCode(), "Unexpected status code");
    }

    @Then("the response should match the {string} json schema")
    public void verifySchema(String schemaFile) {
        response.then().assertThat().body(io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/" + schemaFile));
    }

    @And("the response should contain the created booking details")
    public void verifyContents() {
        System.out.println( response);
        Assertions.assertEquals(context.getSessionContext("firstname"), response.jsonPath().getString("booking.firstname"));
        Assertions.assertEquals(context.getSessionContext("lastname"), response.jsonPath().getString("booking.lastname"));
        String deposit = context.getSessionContext("depositpaid");
        if (deposit != null) {
            Assertions.assertEquals(Boolean.parseBoolean(deposit), response.jsonPath().getBoolean("booking.depositpaid"));
        }
        Assertions.assertEquals(context.getSessionContext("checkin"), response.jsonPath().getString("booking.bookingdates.checkin"));
        Assertions.assertEquals(context.getSessionContext("checkout"), response.jsonPath().getString("booking.bookingdates.checkout"));
//        Assertions.assertEquals(context.getSessionContext("email"), response.jsonPath().getString("email"));
//        Assertions.assertEquals(context.getSessionContext("phone"), response.jsonPath().getString("phone"));
    }

    @And("the response should contain the updated booking details")
    public void verifyUpdatedBookingContents() {
        Assertions.assertEquals(context.getSessionContext("bookingid"),
                response.jsonPath().getString("bookingid"));
        Assertions.assertEquals(context.getSessionContext("firstname"),
                response.jsonPath().getString("booking.firstname"));
        Assertions.assertEquals(context.getSessionContext("lastname"),
                response.jsonPath().getString("booking.lastname"));
        Assertions.assertEquals(Boolean.parseBoolean(context.getSessionContext("depositpaid")),
                response.jsonPath().getBoolean("booking.depositpaid"));
        Assertions.assertEquals(context.getSessionContext("checkin"),
                response.jsonPath().getString("booking.bookingdates.checkin"));
        Assertions.assertEquals(context.getSessionContext("checkout"),
                response.jsonPath().getString("booking.bookingdates.checkout"));
    }

    @And("the retrieved booking should contain the requested details")
    public void verifyRetrievedBookingContents() {
        Assertions.assertEquals(context.getSessionContext("bookingid"), response.jsonPath().getString("bookingid"));
        Assertions.assertEquals(context.getSessionContext("roomid"), response.jsonPath().getString("roomid"));
        Assertions.assertEquals(context.getSessionContext("firstname"), response.jsonPath().getString("firstname"));
        Assertions.assertEquals(context.getSessionContext("lastname"), response.jsonPath().getString("lastname"));
        Assertions.assertEquals(Boolean.parseBoolean(context.getSessionContext("depositpaid")),
                response.jsonPath().getBoolean("depositpaid"));
        Assertions.assertEquals(context.getSessionContext("checkin"), response.jsonPath().getString("bookingdates.checkin"));
        Assertions.assertEquals(context.getSessionContext("checkout"), response.jsonPath().getString("bookingdates.checkout"));
    }

    @Then("the delete response body should be empty")
    public void verifyDeleteResponseIsEmpty() {
        Assertions.assertTrue(response.getBody().asString().isBlank(),
                "Expected an empty response body after deleting a booking");
    }

    @And("the response body should contain {string}")
    public void responseBodyShouldContain(String expectedField) {
        String body = response == null ? null : response.getBody().asString();
        boolean contains = body != null && body.toLowerCase().contains(expectedField.toLowerCase());
        org.junit.jupiter.api.Assertions.assertTrue(contains,
                "Response did not contain expected text: " + expectedField + ". Body: " + body);
    }

}