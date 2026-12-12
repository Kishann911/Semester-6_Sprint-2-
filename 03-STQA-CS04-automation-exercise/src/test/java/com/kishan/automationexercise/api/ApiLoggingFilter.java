package com.kishan.automationexercise.api;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.markuputils.CodeLanguage;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.kishan.automationexercise.utils.ExtentManager;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Logs every API call to the console and to the current test's HTML report entry. */
public class ApiLoggingFilter implements Filter {

    private static final Logger LOG = LoggerFactory.getLogger("API");
    private static final int MAX_BODY = 600;

    @Override
    public Response filter(FilterableRequestSpecification request, FilterableResponseSpecification responseSpec,
                           FilterContext context) {
        Response response = context.next(request, responseSpec);
        String summary = request.getMethod() + " " + request.getURI() + " -> HTTP " + response.statusCode()
                + " (" + response.time() + " ms)";
        String body = abbreviate(response.asString());
        LOG.info("{} {}", summary, body);

        ExtentTest test = ExtentManager.currentTest();
        if (test != null) {
            test.info(summary);
            test.info(MarkupHelper.createCodeBlock(body, CodeLanguage.JSON));
        }
        return response;
    }

    private static String abbreviate(String text) {
        return text.length() <= MAX_BODY ? text : text.substring(0, MAX_BODY) + " ...";
    }
}
