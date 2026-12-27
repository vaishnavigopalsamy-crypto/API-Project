package com.booking.stepdefinitions;

import com.booking.util.ContextHelper;
import io.cucumber.java.After;
import io.cucumber.java.Before;

import static com.booking.util.ContextHelper.getContextHelperInstance;

public class Hooks {

    private final ContextHelper contextHelper = getContextHelperInstance();

    @Before
    public void setUpScenario() {
        contextHelper.reset();
    }

    @After
    public void tearDownScenario() {
        if (contextHelper.getToken() != null) {
            logout();
        }
    }

    private void logout() {
        contextHelper.setResponse(contextHelper.getAuth().postLogoutRequest(contextHelper.getTokenJsonBody()));
        contextHelper.getResponse().then().statusCode(200);
    }
}
