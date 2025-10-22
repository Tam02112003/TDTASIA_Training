package unit.tdtasia.demo.utils.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import unit.tdtasia.demo.utils.ApiErrorCode;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private int status;
    private String message;
    private T data;

    public ApiResponse(ApiErrorCode errorCode, T data) {
        this.status = errorCode.getCode();
        this.message = errorCode.getDefaultMessage();
        this.data = data;
    }
    public ApiResponse(ApiErrorCode errorCode, String customMessage, T data) {
        this.status = errorCode.getCode();
        this.message = customMessage;
        this.data = data;
    }
}

