package general;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.ErrorLoggingFilter;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.mapper.ObjectMapperType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;
import static io.restassured.config.ObjectMapperConfig.objectMapperConfig;

public class BaseService {

    private static final String URL = "https://stellarburgers.education-services.ru";
    private static final String TOKEN_ERROR_MESSAGE = "The token cannot be null or empty";

    public static RequestSpecification baseRequest() {
        RestAssured.config = RestAssured.config().objectMapperConfig(objectMapperConfig().defaultObjectMapperType(ObjectMapperType.GSON));
        return new RequestSpecBuilder()
                .setBaseUri(URL)
                .addHeader("Content-type", "application/json")
                .setRelaxedHTTPSValidation()
                .addFilter(new RequestLoggingFilter())
                .addFilter(new ResponseLoggingFilter())
                .addFilter(new ErrorLoggingFilter())
                .build();
    }

    protected Response doGetRequest(String path) {
        return given()
                .spec(baseRequest())
                .get(path)
                .thenReturn();
    }

    protected Response doGetRequest(String path, String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException(TOKEN_ERROR_MESSAGE);
        }
        return given()
                .spec(baseRequest())
                .header("Authorization", token)
                .get(path)
                .thenReturn();
    }

    protected Response doPostRequest(String path, Object body) {
        return given()
                .spec(baseRequest())
                .body(body)
                .post(path)
                .thenReturn();
    }

    protected Response doPostRequest(String path, Object body, String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException(TOKEN_ERROR_MESSAGE);
        }
        return given()
                .spec(baseRequest())
                .header("Authorization", token)
                .body(body)
                .post(path)
                .thenReturn();
    }

    protected Response doDeleteRequest(String path, String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException(TOKEN_ERROR_MESSAGE);
        }
        return given()
                .spec(baseRequest())
                .header("Authorization", token)
                .delete(path)
                .thenReturn();
    }

    protected Response doPatchRequest(String path, Object body, String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException(TOKEN_ERROR_MESSAGE);
        }
        return given()
                .spec(baseRequest())
                .header("Authorization", token)
                .body(body)
                .patch(path)
                .thenReturn();
    }

    protected Response doPatchRequest(String path, Object body) {
        return given()
                .spec(baseRequest())
                .body(body)
                .patch(path)
                .thenReturn();
    }
}
