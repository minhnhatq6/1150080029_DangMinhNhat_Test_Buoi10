package api.tests;

import api.base.ApiBaseTest;
import io.restassured.http.ContentType;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

/**
 * Class: JsonSchemaValidationTest
 * Mô tả: Kiểm tra tính toàn vẹn cấu trúc dữ liệu trả về từ API (Contract Testing)
 */
public class JsonSchemaValidationTest extends ApiBaseTest {

    @Test(priority = 1, description = "Validate Schema cho danh sách User (Array, Pagination)")
    public void testUserListSchema() {
        System.out.println("--- Chạy Schema Validation: GET /api/users?page=2 ---");
        given()
            .spec(requestSpec)
            .queryParam("page", 2)
        .when()
            .get("/api/users")
        .then()
            .statusCode(200)
            // Lệnh thần thánh: So sánh JSON response với file schema trong thư mục resources
            .body(matchesJsonSchemaInClasspath("schemas/user-list-schema.json"));
    }

    @Test(priority = 2, description = "Validate Schema cho 1 User cụ thể (Nested Object)")
    public void testSingleUserSchema() {
        System.out.println("--- Chạy Schema Validation: GET /api/users/2 ---");
        given()
            .spec(requestSpec)
        .when()
            .get("/api/users/2")
        .then()
            .statusCode(200)
            .body(matchesJsonSchemaInClasspath("schemas/user-schema.json"));
    }

    @Test(priority = 3, description = "Validate Schema khi Tạo mới User (POST)")
    public void testCreateUserSchema() {
        System.out.println("--- Chạy Schema Validation: POST /api/users ---");
        
        String requestBody = "{ \"name\": \"Nhat Dang\", \"job\": \"QA Lead\" }";

        given()
            .spec(requestSpec)
            .body(requestBody)
        .when()
            .post("/api/users")
        .then()
            .statusCode(201)
            .body(matchesJsonSchemaInClasspath("schemas/create-user-schema.json"));
    }

    /**
     * YÊU CẦU DEMO: Thêm field không có trong schema -> Test phải FAIL.
     * Ở đây ta dùng file demo-fail-schema.json (đòi hỏi có số điện thoại).
     */
    @Test(priority = 4, description = "DEMO FAIL: Validation Schema bắt lỗi do cấu trúc sai lệch")
    public void testDemoSchemaFailure() {
        System.out.println("--- Chạy DEMO FAIL Schema Validation ---");
        
        String requestBody = "{ \"name\": \"Nhat Dang\", \"job\": \"QA Lead\" }";

        try {
            given()
                .spec(requestSpec)
                .body(requestBody)
            .when()
                .post("/api/users")
            .then()
                .statusCode(201)
                // Cố tình map với schema sai để ép văng lỗi
                .body(matchesJsonSchemaInClasspath("schemas/demo-fail-schema.json"));
                
        } catch (AssertionError e) {
            System.err.println("✅ [THÀNH CÔNG] JSON Schema Validator đã bắt được lỗi cấu trúc!");
            System.err.println("Chi tiết lỗi văng ra: \n" + e.getMessage());
            // Vì đây là bài Demo cố tình làm lỗi, ta In log ra báo cáo và kết thúc test nhẹ nhàng
        }
    }
}