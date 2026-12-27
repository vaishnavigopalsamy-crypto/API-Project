package com.booking;

import io.cucumber.core.cli.Main;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TestRunner {
    @Test
    void runCucumberScenarios() {
        byte exitCode = Main.run(new String[]{
                "--glue", "com.booking.stepdefinitions",
                "--tags", "@booking_regression",
                "--plugin", "pretty",
                "--plugin", "html:target/cucumber-reports.html",
                "--plugin", "json:target/cucumber.json",
                "classpath:features/create_booking.feature",
                "classpath:features/retrieve_booking.feature",
                "classpath:features/update_booking.feature",
                "classpath:features/delete_booking.feature"
        }, getClass().getClassLoader());
        assertEquals(0, exitCode, "Cucumber scenarios failed");
    }
}