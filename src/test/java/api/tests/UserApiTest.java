package api.tests;

import api.base.ApiBaseTest;
import org.testng.annotations.Test;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

public class UserApiTest extends ApiBaseTest {

    private final String BASE_URI = "https://jsonplaceholder.typicode.com";

    @Test(description = "Lấy danh sách 10 Users")
    public void testGetAllUsers() {
        given()
            .spec(requestSpec).baseUri(BASE_URI)
        .when()
            .get("/users")
        .then()
            .statusCode(200)
            .time(lessThan(3000L))
            .body("size()", equalTo(10));
    }

    @Test(description = "Lấy một User và kiểm tra Schema (có nested address)")
    public void testGetSingleUserAndValidateSchema() {
        given()
            .spec(requestSpec).baseUri(BASE_URI)
        .when()
            .get("/users/1")
        .then()
            .statusCode(200)
            .time(lessThan(3000L))
            .body("id", equalTo(1))
            .body(matchesJsonSchemaInClasspath("schemas/user-schema.json"));
    }
}