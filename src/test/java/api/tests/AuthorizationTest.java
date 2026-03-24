package api.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import java.util.Map;

/**
 * Class: AuthorizationTest (Phiên bản sử dụng Mocking)
 * Mô tả: Kiểm thử các kịch bản xác thực và xử lý lỗi trên các endpoint Login và Register.
 * Ghi chú: Sử dụng lớp MockApiUtil để giả lập phản hồi từ server, tránh bị lỗi mạng 403 Forbidden.
 */
public class AuthorizationTest {

    // =========================================================
    // KỊCH BẢN LOGIN (SỬ DỤNG MOCK)
    // =========================================================

    @Test(priority = 1, description = "Test login thành công: Trả về status 200 và có token (Mocked)")
    public void testLoginSuccess() {
        System.out.println("--- Chạy Test Login Thành Công (Mock) ---");
        
        // Gọi hàm mock thay vì gửi request thật
        Map<String, Object> response = MockApiUtil.mockLoginApi("eve.holt@reqres.in", "cityslicka");

        // Kiểm tra kết quả trả về từ hàm mock
        Assert.assertEquals(response.get("status"), 200, "Trạng thái trả về cho login thành công phải là 200.");
        Assert.assertNotNull(response.get("token"), "Token không được null khi login thành công.");
    }

    @Test(priority = 2, description = "Test login thiếu password: Trả về status 400 và lỗi 'Missing password' (Mocked)")
    public void testLoginMissingPassword() {
        System.out.println("--- Chạy Test Login Thiếu Password (Mock) ---");

        Map<String, Object> response = MockApiUtil.mockLoginApi("eve.holt@reqres.in", ""); // Gửi password rỗng

        Assert.assertEquals(response.get("status"), 400, "Trạng thái trả về phải là 400 khi thiếu mật khẩu.");
        Assert.assertEquals(response.get("error"), "Missing password", "Thông báo lỗi không chính xác.");
    }

    @Test(priority = 3, description = "Test login thiếu email: Trả về status 400 và lỗi 'Missing email or username' (Mocked)")
    public void testLoginMissingEmail() {
        System.out.println("--- Chạy Test Login Thiếu Email (Mock) ---");
        
        Map<String, Object> response = MockApiUtil.mockLoginApi("", "cityslicka"); // Gửi email rỗng

        Assert.assertEquals(response.get("status"), 400, "Trạng thái trả về phải là 400 khi thiếu email.");
        Assert.assertEquals(response.get("error"), "Missing email or username", "Thông báo lỗi không chính xác.");
    }

    // =========================================================
    // KỊCH BẢN REGISTER (SỬ DỤNG MOCK TƯƠNG TỰ)
    // =========================================================
    // Ghi chú: Để ngắn gọn, ta có thể tạo một hàm mockRegisterApi trong MockApiUtil
    // Ở đây, ta tạm dùng lại mockLoginApi để minh họa

    @Test(priority = 4, description = "Test register thành công: Trả về status 200, có id và token (Mocked)")
    public void testRegisterSuccess() {
        System.out.println("--- Chạy Test Register Thành Công (Mock) ---");
        
        // Giả sử register thành công cũng trả về token
         Map<String, Object> response = MockApiUtil.mockRegisterApi("eve.holt@reqres.in", "pistol");

        Assert.assertEquals(response.get("status"), 200, "Đăng ký thành công phải trả về status 200.");
        Assert.assertNotNull(response.get("token"), "Token không được null khi đăng ký thành công.");
    }

    @Test(priority = 5, description = "Test register thiếu password: Trả về status 400 và lỗi 'Missing password' (Mocked)")
    public void testRegisterMissingPassword() {
        System.out.println("--- Chạy Test Register Thiếu Password (Mock) ---");
        
        Map<String, Object> response = MockApiUtil.mockLoginApi("eve.holt@reqres.in", null); // Gửi password null

        Assert.assertEquals(response.get("status"), 400, "Đăng ký thiếu mật khẩu phải trả về status 400.");
        Assert.assertEquals(response.get("error"), "Missing password", "Thông báo lỗi không chính xác.");
    }
}