package unit.tdtasia.demo.utils.data;

import lombok.Getter;

import java.security.*;


@Getter
public class UserKeyPair {
    private final PrivateKey privateKey;
    private final PublicKey publicKey;

    public UserKeyPair() throws NoSuchAlgorithmException {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048);
        KeyPair pair = keyPairGenerator.generateKeyPair();
        this.privateKey = pair.getPrivate();
        this.publicKey = pair.getPublic();
    }

}
