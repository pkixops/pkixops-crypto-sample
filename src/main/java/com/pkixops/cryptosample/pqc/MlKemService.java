package com.pkixops.cryptosample.pqc;

import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.List;

import javax.crypto.KeyGenerator;

import org.bouncycastle.jcajce.SecretKeyWithEncapsulation;
import org.bouncycastle.jcajce.spec.KEMExtractSpec;
import org.bouncycastle.jcajce.spec.KEMGenerateSpec;
import org.springframework.stereotype.Service;

import com.pkixops.cryptosample.bc.BcProviderConfig;

/**
 * ML-KEM(FIPS 203, 옛 이름 CRYSTALS-Kyber) — NIST가 표준화한 양자내성 키 캡슐화(KEM).
 * RSA/ECDH처럼 "공개키로 상대만 풀 수 있게 감싼다"는 점은 같지만, 암호화가 아니라
 * "공유 비밀(Shared Secret)을 안전하게 전달"하는 용도다 — 그 공유 비밀을 AES 같은
 * 대칭키로 써서 실제 데이터를 암호화한다(이 샘플의 Hybrid 페이지와 같은 결).
 */
@Service
public class MlKemService {

    public static final List<String> PARAMETER_SETS = List.of("ML-KEM-512", "ML-KEM-768", "ML-KEM-1024");
    private static final int SHARED_SECRET_BITS = 256;

    public record KeyPairResult(String publicKeyBase64, String privateKeyBase64) {}
    public record EncapsulateResult(String encapsulationBase64, String sharedSecretBase64) {}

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

    /** 송신자: 상대 공개키로 공유 비밀을 만들고, 상대만 풀 수 있는 캡슐(암호문)을 돌려준다. */
    public EncapsulateResult encapsulate(String publicKeyBase64) {
        try {
            PublicKey publicKey = KeyFactory.getInstance("ML-KEM", BcProviderConfig.PROVIDER)
                    .generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(publicKeyBase64)));
            KeyGenerator keyGenerator = KeyGenerator.getInstance("ML-KEM", BcProviderConfig.PROVIDER);
            keyGenerator.init(new KEMGenerateSpec(publicKey, "AES"), new SecureRandom());
            SecretKeyWithEncapsulation result = (SecretKeyWithEncapsulation) keyGenerator.generateKey();
            return new EncapsulateResult(
                    Base64.getEncoder().encodeToString(result.getEncapsulation()),
                    Base64.getEncoder().encodeToString(result.getEncoded()));
        } catch (GeneralSecurityException | RuntimeException e) {
            throw new IllegalArgumentException("ML-KEM 캡슐화 실패(공개키를 확인하세요): " + e.getMessage(), e);
        }
    }

    /** 수신자: 자기 개인키로 캡슐을 풀어 같은 공유 비밀을 복원한다. */
    public String decapsulate(String encapsulationBase64, String privateKeyBase64) {
        try {
            PrivateKey privateKey = KeyFactory.getInstance("ML-KEM", BcProviderConfig.PROVIDER)
                    .generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKeyBase64)));
            KeyGenerator keyGenerator = KeyGenerator.getInstance("ML-KEM", BcProviderConfig.PROVIDER);
            keyGenerator.init(new KEMExtractSpec.Builder(
                    privateKey, Base64.getDecoder().decode(encapsulationBase64), "AES", SHARED_SECRET_BITS).build());
            SecretKeyWithEncapsulation result = (SecretKeyWithEncapsulation) keyGenerator.generateKey();
            return Base64.getEncoder().encodeToString(result.getEncoded());
        } catch (GeneralSecurityException | RuntimeException e) {
            throw new IllegalArgumentException("ML-KEM 역캡슐화 실패(개인키·캡슐을 확인하세요): " + e.getMessage(), e);
        }
    }
}
