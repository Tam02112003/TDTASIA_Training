package unit.tdtasia.demo.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import unit.tdtasia.demo.dto.request.UserKeyRequest;
import unit.tdtasia.demo.service.UserKeyServices;
import unit.tdtasia.demo.utils.key.KeyUtils;
import unit.tdtasia.demo.utils.response.ApiResponseWrapper;
import java.security.PublicKey;

@Tag(
        name = "User Key API",
        description = "Management of User Key"
)
@RestController
@RequestMapping("/api/user-keys")
public class UserKeyController {
    private final UserKeyServices userKeyServices;

    public UserKeyController(UserKeyServices userKeyServices) {
        this.userKeyServices = userKeyServices;
    }

    @Operation(
            summary = "Create User Key",
            description = "Create User Key",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody,
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(
                            responseCode = "200",
                            description = "Create User Key Successfully"
                    ),
            }
    )

    @PostMapping
    @ApiResponseWrapper("Create User Key Successfully")
    public Object createUserKey(@Valid @RequestBody UserKeyRequest request) {
        try {
            PublicKey publicKey = KeyUtils.getPublicKeyFromString(request.getPublicKeyStr());
            return userKeyServices.createUserKey(request.getUsername(), publicKey);
        }catch (Exception e){
            throw new RuntimeException("Invalid public key format", e);
        }
    }
}
