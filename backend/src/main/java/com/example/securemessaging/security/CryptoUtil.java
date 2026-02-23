package com.example.securemessaging.security;

import org.springframework.stereotype.Component;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Component
public class CryptoUtil {

    // Verifies a signature using the provided public key (Base64 encoded)
// Assumes RSA or ECDSA (e.g. EC). For now let's try EC (P-256) standard WebCrypto.
    public boolean verifySignature(String base64PublicKey, String challenge, String base64Signature) {
        try {
            // WebCrypto Base64 exports often have raw values, ensure pure standard decoding
            String cleanKey = base64PublicKey.replaceAll("\\s+", "").replaceAll("-", "+").replaceAll("_", "/");
            byte[] publicBytes = Base64.getDecoder().decode(cleanKey);
            X509EncodedKeySpec keySpec = new X509EncodedKeySpec(publicBytes);
            
            KeyFactory keyFactory = KeyFactory.getInstance("EC");
            PublicKey publicKey = keyFactory.generatePublic(keySpec);

            // WebCrypto ECDSA P-256 signatures are raw r||s (IEEE P1363 format). 
            // Java 13+ supports 'SHA256withECDSAInP1363Format' native parsing!
            String cleanSig = base64Signature.replaceAll("\\s+", "").replaceAll("-", "+").replaceAll("_", "/");
            byte[] signatureBytes = Base64.getDecoder().decode(cleanSig);
            
            Signature signature = Signature.getInstance("SHA256withECDSAInP1363Format");
            signature.initVerify(publicKey);
            signature.update(challenge.getBytes());

            return signature.verify(signatureBytes);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
