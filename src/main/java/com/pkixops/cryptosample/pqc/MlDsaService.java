package com.pkixops.cryptosample.pqc;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.List;

import org.springframework.stereotype.Service;

import com.pkixops.cryptosample.bc.BcProviderConfig;

/** ML-DSA(FIPS 204, 옛 이름 CRYSTALS-Dilithium) — NIST가 표준화한 양자내성 전자서명. */
@Service
public class MlDsaService {

    public static final List<String> PARAMETER_SETS = List.of("ML-DSA-44", "ML-DSA-65", "ML-DSA-87");
    private static final String SIGNATURE_ALGORITHM = "ML-DSA";

    public record KeyPairResult(String publicKeyBase64, String privateKeyBase64) {}

    public KeyPairResult generateKeyPair(String parameterSet) {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance(parameterSet, BcProviderConfig.PROVIDER);
            KeyPair pair = keyPairGenerator.generateKeyPair();
            return new KeyPairResult(
                    Base64.getEncoder().encodeToString(pair.getPublic().getEncoded()),
                    Base64.getEncoder().encodeToString(pair.getPrivate().getEncoded()));
        } catch (GeneralSecurityException e) {
            throw new IllegalArgumentException("지원하지 않는 파라미터셋입니다: " + parameterSet, e);
        }
    }

    public String sign(String message, String privateKeyBase64) {
        try {
            PrivateKey privateKey = KeyFactory.getInstance(SIGNATURE_ALGORITHM, BcProviderConfig.PROVIDER)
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
            PublicKey publicKey = KeyFactory.getInstance(SIGNATURE_ALGORITHM, BcProviderConfig.PROVIDER)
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
