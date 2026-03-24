package api.tests;

import api.base.ApiBaseTest;
import org.testng.annotations.Test;

import java.util.Collections;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class ReqresGetTest extends ApiBaseTest {

    @Test(description = "Test 1: Lấy danh sách user trang 1")
    public void testGetUsersPage1() {
        System.out.println("--- Test 1: GET /api/users?page=1 ---");
        
        given()
            .spec(requestSpec)             // Áp dụng cấu hình Request từ BaseTest
            .queryParam("page", 1)         // Truyền tham số query ?page=1
        .when()
            .get("/api/users")             // Thực thi HTTP GET
        .then()
            .spec(responseSpec)            // Áp dụng xác minh Response từ BaseTest (JSON, Time < 3s)
            .statusCode(200)               // Mã HTTP phải là 200 OK
            .body("page", equalTo(1))      // Xác minh đang ở trang 1
            .body("total_pages", greaterThan(0)) // Xác minh tổng số trang > 0
            .body("data.size()", greaterThanOrEqualTo(1)); // Xác minh mảng data có chứa ít nhất 1 object
    }

    @Test(description = "Test 2: Lấy danh sách user trang 2 và kiểm tra cấu trúc từng user")
    public void testGetUsersPage2_CheckDataStructure() {
        System.out.println("--- Test 2: GET /api/users?page=2 ---");
        
        given()
            .spec(requestSpec)
            .queryParam("page", 2)
        .when()
            .get("/api/users")
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("page", equalTo(2))
            // Dùng everyItem() để duyệt qua TẤT CẢ các user trong mảng data
            // Dùng everyItem() để duyệt qua TẤT CẢ các user trong mảng data
            // Đảm bảo rằng KHÔNG có user nào bị thiếu các trường thông tin cơ bản
            .body("data.id", everyItem(notNullValue()))
            .body("data.email", everyItem(notNullValue()))
            .body("data.first_name", everyItem(notNullValue()))
            .body("data.last_name", everyItem(notNullValue()))
            .body("data.avatar", everyItem(notNullValue()));
    }

    /**
     * Test 3: Lấy thông tin chi tiết của User ID = 3.
     * Yêu cầu: status 200, email chứa đuôi @reqres.in, first_name không rỗng.
     */
    @Test(description = "Test 3: Lấy chi tiết user id=3")
    public void testGetSingleUser() {
        System.out.println("--- Test 3: GET /api/users/3 ---");
        
        given()
            .spec(requestSpec)
        .when()
            // Truyền trực tiếp path parameter vào URL
            .get("/api/users/3")
        .then()
            .spec(responseSpec)
            .statusCode(200)
            .body("data.id", equalTo(3))
            // Dùng endsWith() để kiểm tra đuôi email chuẩn xác
            .body("data.email", endsWith("@reqres.in"))
            // Dùng not(emptyString()) để đảm bảo tên không được để trống
            .body("data.first_name", not(emptyString()));
    }

    /**
     * Test 4: Truy vấn một User ID không tồn tại (9999).
     * Yêu cầu: status 404 (Not Found), body trả về là một object rỗng {}.
     */
    @Test(description = "Test 4: Gọi API với ID không tồn tại (Lỗi 404)")
    public void testGetUserNotFound() {
        System.out.println("--- Test 4: GET /api/users/9999 ---");
        
        given()
            .spec(requestSpec)
        .when()
            .get("/api/users/9999")
        .then()
            // LƯU Ý: Không dùng .spec(responseSpec) ở đây vì lỗi 404 có thể không trả về JSON
            // Hoặc có thể không đảm bảo thời gian phản hồi như API thành công
            .statusCode(404)
            // Kiểm tra body trả về phải là một object trống (Collections.emptyMap())
            .body("$", equalTo(Collections.emptyMap()));
    }
}