package unit.tdtasia.demo.dto.request;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserKeyRequest {

    @NotBlank(message = "Username is required")
    @Min(value = 3, message = "Username must be at least 3 characters long")
    private String username;

    @NotBlank(message = "Public Key is required")
    private String publicKeyStr;
}
