package com.pkixops.cryptosample.crypto;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.stereotype.Service;

/** AES-GCM(인증 암호화) — 비파괴 데모용으로 매번 새 IV를 만든다. */
@Service
public class AesService {

    public static final List<Integer> KEY_BITS = List.of(128, 192, 256);

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_IV_LENGTH_BYTES = 12;
    private static final int GCM_TAG_LENGTH_BITS = 128;

    public record EncryptedPayload(String ivBase64, String cipherTextBase64) {}

    public String generateKey(int bits) {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            keyGenerator.init(bits);
            return Base64.getEncoder().encodeToString(keyGenerator.generateKey().getEncoded());
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public EncryptedPayload encrypt(String plainText, String keyBase64) {
        try {
            SecretKey key = decodeKey(keyBase64);
            byte[] iv = new byte[GCM_IV_LENGTH_BYTES];
            new SecureRandom().nextBytes(iv);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));
            byte[] cipherText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            return new EncryptedPayload(
                    Base64.getEncoder().encodeToString(iv),
                    Base64.getEncoder().encodeToString(cipherText));
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new IllegalArgumentException("AES 암호화 실패: " + e.getMessage(), e);
        }
    }

    public String decrypt(String ivBase64, String cipherTextBase64, String keyBase64) {
        try {
            SecretKey key = decodeKey(keyBase64);
            byte[] iv = Base64.getDecoder().decode(ivBase64);
            byte[] cipherText = Base64.getDecoder().decode(cipherTextBase64);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv));
            return new String(cipher.doFinal(cipherText), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            throw new IllegalArgumentException("AES 복호화 실패(키·IV·암호문을 확인하세요): " + e.getMessage(), e);
        }
    }

    private static SecretKey decodeKey(String keyBase64) {
        return new SecretKeySpec(Base64.getDecoder().decode(keyBase64), "AES");
    }
}
