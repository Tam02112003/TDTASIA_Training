package unit.tdtasia.demo.dto;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserKeyRequest {
    private String username;
    private String publicKeyStr;
}
