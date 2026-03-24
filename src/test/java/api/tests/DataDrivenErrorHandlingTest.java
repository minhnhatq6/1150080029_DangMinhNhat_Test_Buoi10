package api.tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import java.util.Map;

public class DataDrivenErrorHandlingTest {

    @DataProvider(name = "loginScenarios")
    public Object[][] loginScenarios() {
        return new Object[][] {
            {"eve.holt@reqres.in", "cityslicka", 200, null},
            {"eve.holt@reqres.in", "", 400, "Missing password"},
            {"", "cityslicka", 400, "Missing email or username"},
            {"notexist@reqres.in", "wrongpass", 400, "user not found"}
        };
    }

    @Test(dataProvider = "loginScenarios")
    public void testLoginScenarios(String email, String password, int expectedStatus, String expectedError) {
        // BƯỚC 1: Gọi hàm Mock API
        Map<String, Object> response = MockApiUtil.mockLoginApi(email, password);

        // BƯỚC 2: Kiểm tra kết quả
        Assert.assertEquals(response.get("status"), expectedStatus);
        
        if (expectedError != null) {
            Assert.assertEquals(response.get("error"), expectedError);
        }
    }
}