package com.booking.stepdefinitions.booking;

import com.booking.util.ContextHelper;
import io.cucumber.java.en.When;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

import static com.booking.util.ContextHelper.getContextHelperInstance;

public class CreateBookingStepDefinitions {

    private final ContextHelper contextHelper = getContextHelperInstance();

    @When("user sends POST request to create a booking")
    public void sendPOSTRequestToCreateBooking() {
        if (contextHelper.getBookingDetails().getRoomId() > 0) {
            contextHelper.getBookingDetails().setRoomId(
                    ThreadLocalRandom.current().nextInt(1000, 10000));
        }
        if (contextHelper.getBookingDetails().getBookingDates() != null) {
            String checkIn = contextHelper.getBookingDetails().getBookingDates().getCheckIn();
            String checkOut = contextHelper.getBookingDetails().getBookingDates().getCheckOut();
            try {
                LocalDate checkInDate = checkIn == null || checkIn.isBlank() ? null : LocalDate.parse(checkIn);
                LocalDate checkOutDate = checkOut == null || checkOut.isBlank() ? null : LocalDate.parse(checkOut);
                if (checkInDate != null && checkInDate.isAfter(LocalDate.now())) {
                    contextHelper.getBookingDetails().getBookingDates().setCheckIn(
                            LocalDate.now().plusDays(30).toString());
                }
                if (checkOutDate != null && checkOutDate.isAfter(LocalDate.now())) {
                    contextHelper.getBookingDetails().getBookingDates().setCheckOut(
                            LocalDate.now().plusDays(37).toString());
                }
            } catch (RuntimeException ignored) {
                // Invalid date strings are preserved so negative tests exercise API validation.
            }
        }
        contextHelper.setResponse(contextHelper.getBooking().postCreateBookingRequest(contextHelper.getBookingDetailsJsonBody()));
        if (contextHelper.getResponse().getStatusCode() == 201
                && contextHelper.getResponse().jsonPath().get("bookingid") != null) {
            contextHelper.getBookingDetails().setBookingId(
                    contextHelper.getResponse().jsonPath().getInt("bookingid")
            );
        }
    }
}
