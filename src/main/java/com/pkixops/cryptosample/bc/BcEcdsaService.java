package com.pkixops.cryptosample.bc;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.List;

import org.springframework.stereotype.Service;

/**
 * ECDSA(Brainpool 곡선) — JDK 기본 provider(SunEC)는 NIST 곡선(secp256r1 등)만 지원하고
 * Brainpool(독일 BSI 표준) 곡선은 모른다. BouncyCastle은 Brainpool을 포함해 훨씬 많은 곡선을 지원한다.
 */
@Service
public class BcEcdsaService {

    public static final List<String> CURVES = List.of("brainpoolP256r1", "brainpoolP384r1", "brainpoolP512r1");
    private static final String SIGNATURE_ALGORITHM = "SHA256withECDSA";

    public record KeyPairResult(String publicKeyBase64, String privateKeyBase64) {}

    public KeyPairResult generateKeyPair(String curveName) {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("ECDSA", BcProviderConfig.PROVIDER);
            keyPairGenerator.initialize(new ECGenParameterSpec(curveName));
            KeyPair pair = keyPairGenerator.generateKeyPair();
            return new KeyPairResult(
                    Base64.getEncoder().encodeToString(pair.getPublic().getEncoded()),
                    Base64.getEncoder().encodeToString(pair.getPrivate().getEncoded()));
        } catch (GeneralSecurityException e) {
            throw new IllegalArgumentException("지원하지 않는 곡선입니다: " + curveName, e);
        }
    }

    public String sign(String message, String privateKeyBase64) {
        try {
            PrivateKey privateKey = KeyFactory.getInstance("ECDSA", BcProviderConfig.PROVIDER)
                    .generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKeyBase64)));
            Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM, BcProviderConfig.PROVIDER);
            signature.initSign(privateKey);
            signature.update(message.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(signature.sign());
        } catch (GeneralSecurityException | RuntimeException e) {
            throw new IllegalArgumentException("서명 실패(개인키를 확인하세요): " + e.getMessage(), e);
        }
    }

    public boolean verify(String message, String signatureBase64, String publicKeyBase64) {
        try {
            PublicKey publicKey = KeyFactory.getInstance("ECDSA", BcProviderConfig.PROVIDER)
                    .generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(publicKeyBase64)));
            Signature signature = Signature.getInstance(SIGNATURE_ALGORITHM, BcProviderConfig.PROVIDER);
            signature.initVerify(publicKey);
            signature.update(message.getBytes(StandardCharsets.UTF_8));
            return signature.verify(Base64.getDecoder().decode(signatureBase64));
        } catch (GeneralSecurityException | RuntimeException e) {
            throw new IllegalArgumentException("검증 실패(공개키·서명·원문을 확인하세요): " + e.getMessage(), e);
        }
    }
}
