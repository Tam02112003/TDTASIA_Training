package unit.tdtasia.demo.controller;

import org.springframework.web.bind.annotation.*;
import unit.tdtasia.demo.dto.UserKeyRequest;
import unit.tdtasia.demo.service.UserKeyServices;
import unit.tdtasia.demo.utils.key.KeyUtils;
import unit.tdtasia.demo.utils.response.ApiResponseWrapper;
import java.security.PublicKey;

@RestController
@RequestMapping("/api/user-keys")
public class UserKeyController {
    private final UserKeyServices userKeyServices;

    public UserKeyController(UserKeyServices userKeyServices) {
        this.userKeyServices = userKeyServices;
    }

    @PostMapping
    @ApiResponseWrapper("Create User Key Successfully")
    public Object createUserKey(@RequestBody UserKeyRequest request) {
        try {
            PublicKey publicKey = KeyUtils.getPublicKeyFromString(request.getPublicKeyStr());
            return userKeyServices.createUserKey(request.getUsername(), publicKey);
        }catch (Exception e){
            throw new RuntimeException("Invalid public key format", e);
        }
    }

}
