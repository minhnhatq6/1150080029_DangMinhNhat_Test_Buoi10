package api.models;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Lớp POJO đại diện cho Request Body khi tạo mới hoặc cập nhật User.
 * Jackson sẽ tự động chuyển đổi đối tượng này thành JSON.
 */
public class CreateUserRequest {
    
    @JsonProperty("name")
    private String name;
    
    @JsonProperty("job")
    private String job;

    // Constructor mặc định (Bắt buộc phải có cho Jackson)
    public CreateUserRequest() {}

    // Constructor có tham số để khởi tạo nhanh
    public CreateUserRequest(String name, String job) {
        this.name = name;
        this.job = job;
    }

    // Getters và Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getJob() { return job; }
    public void setJob(String job) { this.job = job; }
}