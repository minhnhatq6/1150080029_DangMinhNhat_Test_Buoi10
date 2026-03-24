package api.tests;

import api.base.ApiBaseTest;
import org.testng.annotations.Test;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

public class CommentApiTest extends ApiBaseTest {

    private final String BASE_URI = "https://jsonplaceholder.typicode.com";

    @Test(description = "Lấy 5 comments của bài đăng số 1 và kiểm tra chi tiết")
    public void testGetCommentsForPost() {
        given()
            .spec(requestSpec).baseUri(BASE_URI)
            .queryParam("postId", 1) // Lọc comment theo postId=1
        .when()
            .get("/comments")
        .then()
            .statusCode(200)
            .time(lessThan(3000L))
            .body("size()", equalTo(5))
            .body("postId", everyItem(equalTo(1))) // Kiểm tra tất cả comment đều thuộc postId 1
            .body("[0]", matchesJsonSchemaInClasspath("schemas/comment-schema.json")); // Kiểm tra schema của comment đầu tiên
    }
}