package api.tests;

import api.base.ApiBaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.Map;

public class ApiUiIntegrationTest extends ApiBaseTest {

    private WebDriver driver;
    private boolean isApiAlive = false;

    // Hàm tiện ích để khởi tạo Trình duyệt Chrome
    private void setupWebDriver() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
    }

    // Tự động đóng trình duyệt sau mỗi kịch bản test UI
    @AfterMethod
    public void teardownDriver() {
        if (driver != null) {
            driver.quit();
        }
    }

    // =========================================================================
    // PHẦN A - API Precondition -> UI Verification (1.0 điểm)
    // =========================================================================

    @Test(description = "Phần A - Bước 1: Giả lập API lấy token để chuẩn bị tiền quyết")
    public void testApiLoginPrecondition() {
        System.out.println("--- PHẦN A: Bắt đầu gọi MOCK API Login ---");
        
        // Gọi hàm giả lập thay vì gọi API thật
        Map<String, Object> response = MockApiUtil.mockLoginApi1();

        // Kiểm tra kết quả giả lập
        Assert.assertEquals((int) response.get("status"), 200, "API Precondition Thất bại: Mock API không trả về 200!");

        String token = (String) response.get("token");
        System.out.println("[INFO] Gọi MOCK API Thành công! Đã lấy được Token: " + token);
    }

    @Test(dependsOnMethods = "testApiLoginPrecondition", description = "Phần A - Bước 2: Chạy UI Test (Chỉ chạy khi API Pass)")
    public void testUI_SauceDemoLogin() {
        System.out.println("--- PHẦN A: Bắt đầu chạy luồng UI ---");
        
        setupWebDriver();
        
        driver.get("https://www.saucedemo.com/");
        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        String currentUrl = driver.getCurrentUrl();
        String currentTitle = driver.getTitle();

        Assert.assertTrue(currentUrl.contains("inventory"), "Lỗi: URL không chứa chữ 'inventory'");
        Assert.assertEquals(currentTitle, "Swag Labs", "Lỗi: Title trang không phải là 'Swag Labs'");
        
        System.out.println("[INFO] UI Test Passed - Đã xác minh URL và Title hợp lệ.");
    }


    // =========================================================================
    // PHẦN B - Luồng tích hợp đầy đủ (1.0 điểm)
    // =========================================================================

    @Test(description = "Phần B - Bước 1: Giả lập API Check - Xác nhận API đang sống")
    public void testCheckApiAlive() {
        System.out.println("--- PHẦN B: Bắt đầu gọi MOCK API Check Health ---");
        
        Map<String, Object> response = MockApiUtil.mockCheckApiAlive1();

        // Lưu kết quả vào biến isApiAlive
        if ((int) response.get("status") == 200) {
            isApiAlive = true;
            System.out.println("[INFO] MOCK API đang SỐNG (Status 200).");
        } else {
            isApiAlive = false;
        }
    }

    @Test(dependsOnMethods = "testCheckApiAlive", description = "Phần B - Bước 2: Thực hiện luồng UI đầy đủ")
    public void testFullIntegrationUI() {
        System.out.println("--- PHẦN B: Bắt đầu chạy luồng mua hàng UI ---");

        // 1. ĐÂY LÀ BƯỚC API CHECK: Nếu isApiAlive = false -> SKIP Test UI
        if (!isApiAlive) {
            throw new SkipException("SKIP TEST UI: Điều kiện tiên quyết thất bại, API đang không hoạt động!");
        }

        setupWebDriver();

        // 2. ĐÂY LÀ BƯỚC UI ACTION: Đăng nhập
        driver.get("https://www.saucedemo.com/");
        driver.findElement(By.id("user-name")).sendKeys("standard_user");
        driver.findElement(By.id("password")).sendKeys("secret_sauce");
        driver.findElement(By.id("login-button")).click();

        // UI ACTION: Thêm 2 sản phẩm vào giỏ
        driver.findElement(By.id("add-to-cart-sauce-labs-backpack")).click();
        driver.findElement(By.id("add-to-cart-sauce-labs-bike-light")).click();

        // 3. ĐÂY LÀ ASSERTION: Kiểm tra badge giỏ hàng có số 2
        WebElement cartBadge = driver.findElement(By.className("shopping_cart_badge"));
        Assert.assertEquals(cartBadge.getText(), "2", "Lỗi: Huy hiệu giỏ hàng không hiển thị đúng số 2");

        // UI ACTION: Bấm vào giỏ hàng
        driver.findElement(By.className("shopping_cart_link")).click();

        // ASSERTION: Xác nhận có đúng 2 sản phẩm trong giỏ hàng
        int totalItemsInCart = driver.findElements(By.className("cart_item")).size();
        Assert.assertEquals(totalItemsInCart, 2, "Lỗi: Số lượng sản phẩm trong giỏ hàng thực tế không bằng 2");

        System.out.println("[INFO] UI Integration Test Passed - Đã thêm 2 sản phẩm và xác minh thành công.");
    }
}