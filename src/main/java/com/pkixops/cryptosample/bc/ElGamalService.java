package com.pkixops.cryptosample.bc;

import java.nio.charset.StandardCharsets;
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

import javax.crypto.Cipher;

import org.springframework.stereotype.Service;

/**
 * ElGamal — JDK에는 아예 없는 공개키 암호화 알고리즘(RSA보다 먼저 나온 고전적 방식, Diffie-Hellman과 같은
 * 이산로그 문제 기반). 데모 속도를 위해 작은 키 크기만 제공 — 운영에는 쓰지 않는다.
 */
@Service
public class ElGamalService {

    public static final List<Integer> KEY_BITS = List.of(256, 512);
    private static final String TRANSFORMATION = "ElGamal/NONE/PKCS1Padding";

    public record KeyPairResult(String publicKeyBase64, String privateKeyBase64) {}

    public KeyPairResult generateKeyPair(int bits) {
        try {
            KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("ElGamal", BcProviderConfig.PROVIDER);
            keyPairGenerator.initialize(bits, new SecureRandom());
            KeyPair pair = keyPairGenerator.generateKeyPair();
            return new KeyPairResult(
                    Base64.getEncoder().encodeToString(pair.getPublic().getEncoded()),
                    Base64.getEncoder().encodeToString(pair.getPrivate().getEncoded()));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    public String encrypt(String plainText, String publicKeyBase64) {
        try {
            PublicKey publicKey = KeyFactory.getInstance("ElGamal", BcProviderConfig.PROVIDER)
                    .generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(publicKeyBase64)));
            Cipher cipher = Cipher.getInstance(TRANSFORMATION, BcProviderConfig.PROVIDER);
            cipher.init(Cipher.ENCRYPT_MODE, publicKey);
            byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(cipherText);
        } catch (GeneralSecurityException | RuntimeException e) {
            throw new IllegalArgumentException(
                    "ElGamal 암호화 실패(평문이 키 크기에 비해 너무 길 수 있습니다): " + e.getMessage(), e);
        }
    }

    public String decrypt(String cipherTextBase64, String privateKeyBase64) {
        try {
            PrivateKey privateKey = KeyFactory.getInstance("ElGamal", BcProviderConfig.PROVIDER)
                    .generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKeyBase64)));
            Cipher cipher = Cipher.getInstance(TRANSFORMATION, BcProviderConfig.PROVIDER);
            cipher.init(Cipher.DECRYPT_MODE, privateKey);
            byte[] plain = cipher.doFinal(Base64.getDecoder().decode(cipherTextBase64));
            return new String(plain, StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | RuntimeException e) {
            throw new IllegalArgumentException("ElGamal 복호화 실패(개인키·암호문을 확인하세요): " + e.getMessage(), e);
        }
    }
}
