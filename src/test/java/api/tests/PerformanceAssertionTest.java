package api.tests;

import api.base.ApiBaseTest;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class PerformanceAssertionTest extends ApiBaseTest {

    @DataProvider(name = "slaDataProvider")
    public Object[][] slaDataProvider() {
        return new Object[][]{
                {"GET", "/users", 2000L, 200},
                {"GET", "/users/2", 1500L, 200},
                {"POST", "/users", 3000L, 201},
                {"GET", "/posts/1", 2000L, 200}, 
                {"DELETE", "/users/2", 1500L, 200} 
        };
    }

    @Test(dataProvider = "slaDataProvider", description = "Kiểm tra SLA và logic cơ bản cho các Endpoint")
    public void testSlaAndPerformance(String method, String endpoint, Long maxMs, int expectedStatus) {
        callApiAndVerifySla(method, endpoint, maxMs, expectedStatus);
    }

    @Step("Gọi {method} {endpoint} - SLA: {maxMs}ms")
    public void callApiAndVerifySla(String method, String endpoint, Long maxMs, int expectedStatus) {
        
        var request = given()
                .baseUri("https://jsonplaceholder.typicode.com")
                .contentType("application/json");
        
        // Thêm body giả lập cho các request POST
        if (method.equalsIgnoreCase("POST")) {
            Map<String, String> body = new HashMap<>();
            body.put("name", "Performance Test");
            body.put("username", "tester");
            request.body(body);
        }

        Response response = null;
        
        // Thực thi request
        if (method.equalsIgnoreCase("GET")) {
            response = request.when().get(endpoint);
        } else if (method.equalsIgnoreCase("POST")) {
            response = request.when().post(endpoint);
        } else if (method.equalsIgnoreCase("DELETE")) {
            response = request.when().delete(endpoint);
        }

        long actualTime = response.getTime();
        System.out.println("[INFO] Gọi " + method + " " + endpoint + " | Thực tế: " + actualTime + "ms | SLA tối đa: " + maxMs + "ms");
        
        // 1. Kiểm tra Status Code
        response.then().statusCode(expectedStatus);

        // 2. Kiểm tra SLA (Thời gian phản hồi)
        response.then().time(lessThan(maxMs));

        // 3. Kiểm tra Assertion bổ sung (Truyền thêm method vào để phân biệt)
        verifyAdditionalLogic(method, endpoint, response);
    }

    private void verifyAdditionalLogic(String method, String endpoint, Response response) {
        // Đã thêm check "method.equalsIgnoreCase()" để không bị dính chùm giữa GET và DELETE
        if (method.equalsIgnoreCase("GET") && endpoint.equals("/users") && response.getStatusCode() == 200) {
            response.then().body("size()", greaterThanOrEqualTo(1));
        } else if (method.equalsIgnoreCase("GET") && endpoint.equals("/users/2") && response.getStatusCode() == 200) {
            response.then().body("id", equalTo(2));
        } else if (method.equalsIgnoreCase("POST") && endpoint.equals("/users") && response.getStatusCode() == 201) {
            response.then().body("id", notNullValue());
        }
    }

    @Test(description = "Mô phỏng monitoring: Chạy 10 lần liên tiếp và tính toán thống kê")
    public void testPerformanceMonitoringLoop() {
        String endpoint = "/users";
        List<Long> responseTimes = new ArrayList<>();
        int iterations = 10;

        System.out.println("--- Bắt đầu chạy Monitoring 10 lần cho " + endpoint + " ---");

        for (int i = 1; i <= iterations; i++) {
            
            long time = given()
                    .baseUri("https://jsonplaceholder.typicode.com")
                    .when().get(endpoint)
                    .then().extract().time();
            
            responseTimes.add(time);
            System.out.println("Lần chạy " + i + ": " + time + "ms");
        }

        // Tính toán Min, Max, Average
        long min = Collections.min(responseTimes);
        long max = Collections.max(responseTimes);
        double avg = responseTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);

        System.out.println("--- KẾT QUẢ MONITORING ---");
        System.out.println("Average Response Time: " + String.format("%.2f", avg) + "ms");
        System.out.println("Min Response Time: " + min + "ms");
        System.out.println("Max Response Time: " + max + "ms");

        // Assertion SLA trung bình
        Assert.assertTrue(avg < 3000, "Thời gian phản hồi trung bình vượt quá 3000ms!");
    }
}