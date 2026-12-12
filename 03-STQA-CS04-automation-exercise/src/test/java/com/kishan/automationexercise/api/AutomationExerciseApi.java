package com.kishan.automationexercise.api;

import com.kishan.automationexercise.config.Config;
import com.kishan.automationexercise.models.User;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Thin client for the public API documented at https://automationexercise.com/api_list.
 *
 * <p>One method per documented endpoint keeps the API tests readable, and the UI tests
 * reuse {@link #createAccount(User)} / {@link #deleteAccount(String, String)} to set up and
 * clean up users much faster than through the browser.</p>
 */
public final class AutomationExerciseApi {

    private static final Logger LOG = LoggerFactory.getLogger(AutomationExerciseApi.class);
    private static final RequestSpecification SPEC = buildSpec();

    private AutomationExerciseApi() {
    }

    // ---------- Products & brands ----------

    public static ApiResponse getProductsList() {
        return call(() -> request().get("/productsList"));
    }

    public static ApiResponse postProductsList() {
        return call(() -> request().post("/productsList"));
    }

    public static ApiResponse getBrandsList() {
        return call(() -> request().get("/brandsList"));
    }

    public static ApiResponse putBrandsList() {
        return call(() -> request().put("/brandsList"));
    }

    public static ApiResponse searchProduct(String term) {
        return call(() -> request().formParam("search_product", term).post("/searchProduct"));
    }

    public static ApiResponse searchProductWithoutParameter() {
        return call(() -> request().post("/searchProduct"));
    }

    // ---------- Login ----------

    public static ApiResponse verifyLogin(String email, String password) {
        return call(() -> request().formParam("email", email).formParam("password", password)
                .post("/verifyLogin"));
    }

    public static ApiResponse verifyLoginWithoutEmail(String password) {
        return call(() -> request().formParam("password", password).post("/verifyLogin"));
    }

    public static ApiResponse deleteVerifyLogin() {
        return call(() -> request().delete("/verifyLogin"));
    }

    // ---------- Accounts ----------

    public static ApiResponse createAccount(User user) {
        return call(() -> request().formParams(accountForm(user)).post("/createAccount"));
    }

    public static ApiResponse updateAccount(User user) {
        return call(() -> request().formParams(accountForm(user)).put("/updateAccount"));
    }

    public static ApiResponse deleteAccount(String email, String password) {
        return call(() -> request().formParam("email", email).formParam("password", password)
                .delete("/deleteAccount"));
    }

    public static ApiResponse getUserDetailByEmail(String email) {
        return call(() -> request().queryParam("email", email).get("/getUserDetailByEmail"));
    }

    // ---------- helpers ----------

    private static ApiResponse call(Supplier<io.restassured.response.Response> invocation) {
        try {
            return new ApiResponse(invocation.get());
        } catch (Exception first) {
            if (!isNetworkFailure(first)) {
                throw first;
            }
            LOG.warn("Transient API network failure ({}) - retrying request once", first.toString());
            return new ApiResponse(invocation.get());
        }
    }

    private static boolean isNetworkFailure(Throwable t) {
        for (Throwable cur = t; cur != null; cur = cur.getCause()) {
            if (cur instanceof IOException) {
                return true;
            }
        }
        return false;
    }

    private static RequestSpecification request() {
        return RestAssured.given().spec(SPEC);
    }

    private static Map<String, String> accountForm(User user) {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("name", user.name());
        form.put("email", user.email());
        form.put("password", user.password());
        form.put("title", user.title());
        form.put("birth_date", user.birthDay());
        form.put("birth_month", user.birthMonth());
        form.put("birth_year", user.birthYear());
        form.put("firstname", user.firstName());
        form.put("lastname", user.lastName());
        form.put("company", user.company());
        form.put("address1", user.address1());
        form.put("address2", user.address2());
        form.put("country", user.country());
        form.put("zipcode", user.zipcode());
        form.put("state", user.state());
        form.put("city", user.city());
        form.put("mobile_number", user.mobileNumber());
        return form;
    }

    private static RequestSpecification buildSpec() {
        int timeoutMillis = Config.apiTimeoutSeconds() * 1000;
        RestAssuredConfig config = RestAssuredConfig.config().httpClient(HttpClientConfig.httpClientConfig()
                .setParam("http.connection.timeout", timeoutMillis)
                .setParam("http.socket.timeout", timeoutMillis));
        return new RequestSpecBuilder()
                .setBaseUri(Config.apiBaseUrl())
                .setConfig(config)
                .setContentType(ContentType.URLENC.withCharset("UTF-8"))
                .addFilter(new ApiLoggingFilter())
                .build();
    }
}
