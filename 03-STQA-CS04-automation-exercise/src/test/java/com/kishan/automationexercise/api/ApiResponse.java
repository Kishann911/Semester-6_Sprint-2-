package com.kishan.automationexercise.api;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

/**
 * Wraps a REST Assured {@link Response} from automationexercise.com.
 *
 * <p>Quirk of this API: the HTTP status is (almost) always 200 and the real result code is
 * inside the JSON body as {@code responseCode}. The {@code Content-Type} header is also
 * often {@code text/html}, so REST Assured cannot auto-detect JSON - we therefore parse the
 * body string explicitly with {@link JsonPath#from(String)}.</p>
 */
public final class ApiResponse {

    private final Response raw;
    private final JsonPath json;

    ApiResponse(Response raw) {
        this.raw = raw;
        String body = raw.asString().trim();
        if (!body.startsWith("{")) {
            // e.g. a Cloudflare error page when the shared demo server is overloaded
            throw new IllegalStateException("Expected a JSON body but got HTTP " + raw.statusCode() + ": "
                    + body.substring(0, Math.min(body.length(), 200)));
        }
        this.json = JsonPath.from(body);
    }

    /** HTTP status line code (transport level). */
    public int httpStatus() {
        return raw.statusCode();
    }

    /** Business result code from the JSON body, e.g. 200, 201, 400, 404, 405. */
    public int responseCode() {
        return json.getInt("responseCode");
    }

    public String message() {
        return json.getString("message");
    }

    public JsonPath json() {
        return json;
    }

    public long timeMillis() {
        return raw.time();
    }

    @Override
    public String toString() {
        return "HTTP " + httpStatus() + " " + raw.asString();
    }
}
