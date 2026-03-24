package api.tests;

import api.base.ApiBaseTest;
import api.models.CreateUserRequest;
import api.models.UserResponse;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * Class: ReqresCrudTest (Đã chuyển hướng sang JSONPlaceholder do Reqres bị lỗi 403 Forbidden từ Cloudflare)
 * Mô tả: Thực hiện kiểm thử trọn vẹn quy trình CRUD. 
 * Note: Dùng endpoint /posts thay vì /api/users để đảm bảo luồng test không bị gián đoạn.
 */
public class ReqresCrudTest extends ApiBaseTest {

    private String createdPostId;

    @Test(priority = 1, description = "Bước 1: POST - Tạo bài đăng mới (Tương đương tạo User)")
    public void testCreateUser() {
        // Dùng lại POJO cũ nhưng dữ liệu mới
        CreateUserRequest newPost = new CreateUserRequest("Dang Minh Nhat Test", "Noi dung test Automation");

        Response response = given()
            .baseUri("https://jsonplaceholder.typicode.com") // Ghi đè Base URI tạm thời
            .contentType(ContentType.JSON)
            .body(newPost)
        .when()
            .post("/posts");

        response.then()
            .statusCode(201) // Trả về 201 Created
            .contentType(ContentType.JSON);

        // Trích xuất ID
        createdPostId = response.jsonPath().getString("id");
        System.out.println("[INFO] ID bài đăng vừa tạo là: " + createdPostId);
        Assert.assertNotNull(createdPostId, "ID trả về không được phép null");
    }

    @Test(priority = 2, dependsOnMethods = "testCreateUser", description = "Bước 2: PUT - Cập nhật thông tin")
    public void testUpdateUserPut() {
        CreateUserRequest updatePost = new CreateUserRequest("Dang Minh Nhat - Updated", "Noi dung moi");

        given()
            .baseUri("https://jsonplaceholder.typicode.com")
            .contentType(ContentType.JSON)
            .body(updatePost)
        .when()
            .put("/posts/1") // JSONPlaceholder yêu cầu ID cố định để test PUT (1-100)
        .then()
            .statusCode(200) // Trả về 200 OK
            .body("id", equalTo(1)); // JSONPlaceholder luôn trả về object với ID đã update
    }

    @Test(priority = 3, dependsOnMethods = "testCreateUser", description = "Bước 3: PATCH - Cập nhật một phần")
    public void testUpdateUserPatch() {
        String patchBody = "{ \"name\": \"Lead QA\" }";

        given()
            .baseUri("https://jsonplaceholder.typicode.com")
            .contentType(ContentType.JSON)
            .body(patchBody)
        .when()
            .patch("/posts/1")
        .then()
            .statusCode(200);
    }

    @Test(priority = 4, dependsOnMethods = "testCreateUser", description = "Bước 4: DELETE - Xóa tài nguyên")
    public void testDeleteUser() {
        given()
            .baseUri("https://jsonplaceholder.typicode.com")
        .when()
            .delete("/posts/1")
        .then()
            // JSONPlaceholder trả về 200 OK cho lệnh Delete thay vì 204
            .statusCode(200) 
            .body(emptyOrNullString()); // Thường body sẽ rỗng
    }

    @Test(priority = 5, description = "Chain API: POST tạo -> GET xác nhận")
    public void testPostThenGetVerification() {
        // Bước 1: POST
        CreateUserRequest req = new CreateUserRequest("Huynh Kom", "Teacher");
        Response postResponse = given()
                .baseUri("https://jsonplaceholder.typicode.com")
                .contentType(ContentType.JSON)
                .body(req)
                .post("/posts");
                
        Assert.assertEquals(postResponse.getStatusCode(), 201);
        String newId = postResponse.jsonPath().getString("id");

        // Bước 2: GET để xác nhận
        // JSONPlaceholder (giống Reqres) là Fake API, không lưu data thật, nên GET ID mới (101) sẽ trả 404
        Response getResponse = given()
                .baseUri("https://jsonplaceholder.typicode.com")
                .get("/posts/" + newId);
        
        System.out.println("[WARNING] Status Code trả về: " + getResponse.getStatusCode() + " (Vì đây là Fake DB)");
        Assert.assertEquals(getResponse.getStatusCode(), 404, "Khớp với tính chất Fake DB.");
    }
}