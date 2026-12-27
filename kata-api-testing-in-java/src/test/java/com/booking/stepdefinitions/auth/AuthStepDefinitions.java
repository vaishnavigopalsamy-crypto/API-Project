package com.booking.stepdefinitions.auth;

import com.booking.entities.LoginRequestBody;
import com.booking.util.ContextHelper;
import io.cucumber.java.en.Given;

import static com.booking.util.ContextHelper.getContextHelperInstance;
import static com.booking.util.PropertiesReader.getProperty;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.not;

public class AuthStepDefinitions {

    private final ContextHelper contextHelper = getContextHelperInstance();

    @Given("user logged in as an admin")
    public void loginAsAnAdmin() {
        LoginRequestBody userCredentials = new LoginRequestBody(getProperty("user.name"), getProperty("user.password"));
        String requestBody = contextHelper.getGson().toJson(userCredentials);
        contextHelper.setResponse(contextHelper.getAuth().postLoginRequest(requestBody));
        contextHelper.getResponse().then().statusCode(200);

        String token = contextHelper.getResponse().getCookie("token");
        if (token == null || token.isBlank()) {
            token = contextHelper.getResponse().jsonPath().getString("token");
        }
        contextHelper.setToken(token);
        org.junit.jupiter.api.Assertions.assertTrue(token != null && !token.isBlank(), "Login response did not contain an auth token");
    }

    @Given("access token is valid")
    public void validateAccessToken() {
        contextHelper.setResponse(contextHelper.getAuth().postValidateRequest(contextHelper.getTokenJsonBody()));
        contextHelper.getResponse().then().statusCode(200);
    }
}
