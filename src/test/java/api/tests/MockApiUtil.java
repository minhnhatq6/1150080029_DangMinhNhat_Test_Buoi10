package api.tests;

import java.util.HashMap;
import java.util.Map;

/**
 * Lớp này chứa các hàm giả lập (Mock) API để test logic mà không cần phụ thuộc vào mạng.
 */
public class MockApiUtil {

    public static Map<String, Object> mockLoginApi(String email, String password) {
        Map<String, Object> response = new HashMap<>();

        // Giả lập logic của server reqres.in
        if (email == null || email.isEmpty()) {
            response.put("status", 400);
            response.put("error", "Missing email or username");
            return response;
        }

        if (password == null || password.isEmpty()) {
            response.put("status", 400);
            response.put("error", "Missing password");
            return response;
        }
        
        if (email.equals("eve.holt@reqres.in") && password.equals("cityslicka")) {
            // Giả lập server trả về token nếu login đúng
            response.put("status", 200);
            response.put("token", "QpwL5tke4Pnpja7X4_mocked");
            return response;
        }

        // Giả lập server trả về lỗi 400 nếu thông tin sai
        response.put("status", 400);
        response.put("error", "user not found");
        return response;
    }
        // Hàm MOCK mới cho Register
    public static Map<String, Object> mockRegisterApi(String email, String password) {
        Map<String, Object> response = new HashMap<>();

        if (email == null || email.isEmpty() || password == null || password.isEmpty()) {
            response.put("status", 400);
            response.put("error", "Missing email or password");
            return response;
        }

        if (email.equals("eve.holt@reqres.in") && password.equals("pistol")) {
            response.put("status", 200);
            response.put("id", 4);
            response.put("token", "QpwL5tke4Pnpja7X4_mocked_register");
            return response;
        }

        // Các trường hợp register khác (có thể thêm sau)
        response.put("status", 400);
        response.put("error", "Note: Only defined users succeed registration");
        return response;
    }
        public static Map<String, Object> mockLoginApi1() {
        Map<String, Object> fakeResponse = new HashMap<>();
        fakeResponse.put("status", 200);
        fakeResponse.put("token", "qpwl5tke4pnpja7x4_mocked_token");
        return fakeResponse;
    }

    /**
     * Giả lập API check health /api/users
     * @return Một Map chứa status code giả
     */
    public static Map<String, Object> mockCheckApiAlive1() {
        Map<String, Object> fakeResponse = new HashMap<>();
        fakeResponse.put("status", 200);
        return fakeResponse;
    }
}