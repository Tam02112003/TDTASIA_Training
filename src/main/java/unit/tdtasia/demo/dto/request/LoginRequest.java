package unit.tdtasia.demo.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    // @Min(value = 8, message = "Password must be at least 8 characters long")
    // @Pattern(message = "Password must contain at least one uppercase letter, one lowercase letter, one digit, and one special character",
    //         regexp = ("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$")
    // )
    private String password;
}
