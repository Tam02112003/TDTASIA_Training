package unit.tdtasia.demo.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import unit.tdtasia.demo.entity.UserKey;
import unit.tdtasia.demo.repository.UserKeyRepository;

import java.security.PublicKey;
import java.util.Base64;
@Slf4j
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
        log.info("Created user key: {}", userKey);
        return userKeyRepository.save(userKey);
    }

}
