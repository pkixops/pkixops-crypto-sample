package com.pkixops.cryptosample.bc;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Service;

/**
 * SEED — 한국 국가표준(KS X 1213) 128bit 블록 암호. JDK 기본 provider(SunJCE)에는 없고
 * BouncyCastle에만 있어서, "JDK가 못 주는 알고리즘"을 보여주는 예로 넣었다.
 */
@Service
public class SeedCipherService {

    private static final String TRANSFORMATION = "SEED/CBC/PKCS7Padding";
    private static final int IV_LENGTH_BYTES = 16; // SEED 블록 크기 = 16바이트(128bit)

    public record EncryptedPayload(String ivBase64, String cipherTextBase64) {}

    public record KeyAndIv(String keyBase64, String ivBase64) {}

    public String generateKey() {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("SEED", BcProviderConfig.PROVIDER);
            keyGenerator.init(128);
            return Base64.getEncoder().encodeToString(keyGenerator.generateKey().getEncoded());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    /** 네이티브(JNI) 구현과 같은 키·IV로 비교하기 위한 생성 — 키·IV 모두 랜덤 16바이트. */
    public KeyAndIv generateKeyAndIv() {
        byte[] key = new byte[IV_LENGTH_BYTES];
        byte[] iv = new byte[IV_LENGTH_BYTES];
        SecureRandom random = new SecureRandom();
        random.nextBytes(key);
        random.nextBytes(iv);
        return new KeyAndIv(Base64.getEncoder().encodeToString(key), Base64.getEncoder().encodeToString(iv));
    }

    /** generate()와 달리 IV를 랜덤으로 만들지 않고 그대로 써서, 다른 구현과 같은 IV로 비교할 수 있게 한다. */
    public String encryptWithIv(String plainText, String keyBase64, String ivBase64) {
        try {
            SecretKey key = decodeKey(keyBase64);
            byte[] iv = Base64.getDecoder().decode(ivBase64);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION, BcProviderConfig.PROVIDER);
            cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));
            byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(cipherText);
        } catch (GeneralSecurityException | RuntimeException e) {
            throw new IllegalArgumentException("SEED 암호화 실패: " + e.getMessage(), e);
        }
    }

    public EncryptedPayload encrypt(String plainText, String keyBase64) {
        try {
            SecretKey key = decodeKey(keyBase64);
            byte[] iv = new byte[IV_LENGTH_BYTES];
            new SecureRandom().nextBytes(iv);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION, BcProviderConfig.PROVIDER);
            cipher.init(Cipher.ENCRYPT_MODE, key, new IvParameterSpec(iv));
            byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return new EncryptedPayload(
                    Base64.getEncoder().encodeToString(iv),
                    Base64.getEncoder().encodeToString(cipherText));
        } catch (GeneralSecurityException | RuntimeException e) {
            throw new IllegalArgumentException("SEED 암호화 실패: " + e.getMessage(), e);
        }
    }

    public String decrypt(String ivBase64, String cipherTextBase64, String keyBase64) {
        try {
            SecretKey key = decodeKey(keyBase64);
            byte[] iv = Base64.getDecoder().decode(ivBase64);
            byte[] cipherText = Base64.getDecoder().decode(cipherTextBase64);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION, BcProviderConfig.PROVIDER);
            cipher.init(Cipher.DECRYPT_MODE, key, new IvParameterSpec(iv));
            return new String(cipher.doFinal(cipherText), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | RuntimeException e) {
            throw new IllegalArgumentException("SEED 복호화 실패(키·IV·암호문을 확인하세요): " + e.getMessage(), e);
        }
    }

    private static SecretKey decodeKey(String keyBase64) {
        return new SecretKeySpec(Base64.getDecoder().decode(keyBase64), "SEED");
    }
}
