package com.taskflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema
public class ApiResponseDTO<T> {

    @Schema(description= "Success status", example="true")
    private boolean success;

    @Schema(description = "Response message", example="Task created successfully")
    private String message;

    @Schema(description = "Repsonse data")
    private T data;

    @Schema(description = "Error details (if any)")
    private String error;

    // Helper methods for common responses
    public static <T> ApiResponseDTO<T> success(String message, T data) {
      return new ApiResponseDTO<>(true, message, data, null);
    }

    public static <T> ApiResponseDTO<T> error(String message, String error) {
        return new ApiResponseDTO<>(false, message, null, error);
    }
}
