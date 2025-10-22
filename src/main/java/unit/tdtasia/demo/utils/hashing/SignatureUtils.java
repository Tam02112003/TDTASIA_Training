package unit.tdtasia.demo.utils.hashing;

import lombok.extern.slf4j.Slf4j;
import unit.tdtasia.demo.entity.Product;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.util.Base64;

@Slf4j
public class SignatureUtils {
    public static String sign(String data, PrivateKey privateKey) throws Exception{
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(privateKey);
        signature.update(data.getBytes());
        return Base64.getEncoder().encodeToString(signature.sign());
    }

    public static boolean verifySignature(String data, String signatureStr, PublicKey publicKey) {
        try {
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initVerify(publicKey);
            signature.update(data.getBytes());
            byte[] signatureBytes = Base64.getDecoder().decode(signatureStr);
            return signature.verify(signatureBytes);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("Signature verification failed for data {}: {}", data, e.getMessage());

            return false;
        }
    }

    public static boolean verifyProductTransfer(String oldOwner, String newOwner, Product product, String signatureStr, PublicKey ownerPublicKey) {
        // Ví dụ data string = oldOwner + newOwner + product.tokenId
        String data = String.format("{\"oldOwner\":\"%s\",\"newOwner\":\"%s\",\"tokenId\":\"%s\"}",
                oldOwner, newOwner, product.getTokenId());

        return verifySignature(data, signatureStr, ownerPublicKey);
    }


}
