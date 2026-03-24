package api.tests;

import api.base.ApiBaseTest;
import api.models.Post;
import org.testng.annotations.Test;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.*;

public class PostApiTest extends ApiBaseTest {
    
    private final String BASE_URI = "https://jsonplaceholder.typicode.com";

    @Test(description = "Lấy danh sách tất cả bài đăng")
    public void testGetAllPosts() {
        given()
            .spec(requestSpec).baseUri(BASE_URI)
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .time(lessThan(3000L))
            .body("size()", greaterThan(0));
    }

    @Test(description = "Lấy một bài đăng cụ thể (id=1)")
    public void testGetSinglePost() {
        given()
            .spec(requestSpec).baseUri(BASE_URI)
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200)
            .time(lessThan(3000L))
            .body("id", equalTo(1))
            .body(matchesJsonSchemaInClasspath("schemas/post-schema.json"));
    }
    
    @Test(description = "Tạo một bài đăng mới")
    public void testCreatePost() {
        Post newPost = new Post(10, "Đây là tiêu đề bài test", "Đây là nội dung bài test automation");

        given()
            .spec(requestSpec).baseUri(BASE_URI)
            .body(newPost)
        .when()
            .post("/posts")
        .then()
            .statusCode(201)
            .time(lessThan(3000L))
            .body("title", equalTo("Đây là tiêu đề bài test"))
            .body("id", notNullValue());
    }

    @Test(description = "Cập nhật toàn bộ một bài đăng (PUT)")
    public void testUpdatePost() {
        Post updatedPost = new Post(1, "Tiêu đề đã được cập nhật", "Nội dung đã được cập nhật hoàn toàn");

        given()
            .spec(requestSpec).baseUri(BASE_URI)
            .body(updatedPost)
        .when()
            .put("/posts/1")
        .then()
            .statusCode(200)
            .time(lessThan(3000L))
            .body("title", equalTo("Tiêu đề đã được cập nhật"));
    }

    @Test(description = "Xóa một bài đăng")
    public void testDeletePost() {
        given()
            .spec(requestSpec).baseUri(BASE_URI)
        .when()
            .delete("/posts/1")
        .then()
            .statusCode(200) // JSONPlaceholder trả về 200 cho lệnh DELETE
            .time(lessThan(3000L));
    }
}