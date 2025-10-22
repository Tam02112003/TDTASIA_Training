package unit.tdtasia.demo.service;

import org.springframework.stereotype.Service;
import unit.tdtasia.demo.entity.UserKey;
import unit.tdtasia.demo.repository.UserKeyRepository;

import java.security.PublicKey;
import java.util.Base64;

@Service
public class UserKeyServices {
    private final UserKeyRepository userKeyRepository;

    public UserKeyServices(UserKeyRepository userKeyRepository) {
        this.userKeyRepository = userKeyRepository;
    }

    public UserKey createUserKey(String username, PublicKey publicKey){
        if(userKeyRepository.findByUsername(username).isPresent()){
            throw new RuntimeException("Username already exists");
        }
        UserKey userKey = UserKey.builder()
                .username(username)
                .publicKey(Base64.getEncoder().encodeToString(publicKey.getEncoded()))
                .build();
        return userKeyRepository.save(userKey);
    }
}
