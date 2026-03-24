package api.base;

import org.testng.annotations.BeforeClass;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import static org.hamcrest.Matchers.lessThan;

/**
 * Lớp cơ sở (Base Class) cho tất cả các kịch bản kiểm thử API.
 * CHỈ chứa các cấu hình chung nhất như Logging, ContentType.
 * KHÔNG chứa BaseURI cụ thể để các lớp con tự định nghĩa.
 */
public class ApiBaseTest {

    protected RequestSpecification requestSpec;
    protected ResponseSpecification responseSpec;

    @BeforeClass
    public void setupApiSpec() {
        System.out.println("KHỞI TẠO CẤU HÌNH API BASE TEST CHUNG");

        // 1. Cấu hình Request chung: Chỉ log và đặt Content-Type
        requestSpec = new RequestSpecBuilder()
            .setContentType(ContentType.JSON)
            .addFilter(new RequestLoggingFilter()) // Log request đi
            .addFilter(new ResponseLoggingFilter()) // Log response về
            .build();
        
        // 2. Cấu hình Response chung: Chỉ check SLA < 3s
        responseSpec = new ResponseSpecBuilder()
            .expectResponseTime(lessThan(3000L))
            .build();
    }
}