package unit.tdtasia.demo.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import unit.tdtasia.demo.service.UserKeyServices;
import unit.tdtasia.demo.utils.KeyUtils;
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
    public Object createUserKey(@RequestParam String username,@RequestParam String publicKeyStr) {
        try {
            PublicKey publicKey = KeyUtils.getPublicKeyFromString(publicKeyStr);
            return userKeyServices.createUserKey(username, publicKey);
        }catch (Exception e){
            throw new RuntimeException("Invalid public key format", e);
        }
    }

}
