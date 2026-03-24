package api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Lớp POJO đại diện cho Response Body trả về từ máy chủ.
 * @JsonIgnoreProperties(ignoreUnknown = true) giúp bỏ qua các field dư thừa từ server mà ta không quan tâm.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserResponse {

    @JsonProperty("id")
    private Integer id; // Sửa từ String sang Integer

    

    @JsonProperty("name")
    private String name;

    @JsonProperty("job")
    private String job;

    @JsonProperty("createdAt")
    private String createdAt;

    @JsonProperty("updatedAt")
    private String updatedAt;

    // Getters
    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getJob() { return job; }
    public String getCreatedAt() { return createdAt; }
    public String getUpdatedAt() { return updatedAt; }
}