package unit.tdtasia.demo.utils.key;

import lombok.extern.slf4j.Slf4j;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Slf4j
public class KeyUtils {

    public static PublicKey getPublicKeyFromString(String keyStr) {
        if (keyStr == null || keyStr.isBlank()) {
            throw new IllegalArgumentException("Public key is required");
        }

        try {
            // Làm sạch tất cả ký tự thừa
            String sanitized = keyStr
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\r?\\n", "")
                    .replaceAll("\\s+", "");

            byte[] keyBytes = Base64.getDecoder().decode(sanitized);
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(keyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            return keyFactory.generatePublic(keySpec);

        } catch (Exception e) {
            log.error("Invalid public key format: {}", e.getMessage());
            throw new IllegalArgumentException("Invalid public key format", e);
        }
    }
}


