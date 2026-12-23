package com.pkixops.cryptosample.nativecore;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.stereotype.Service;

import com.pkixops.cryptocore.SeedNative;

/**
 * pkixops-crypto-core의 C/JNI SEED 구현을 감싼 서비스.
 * BouncyCastle SEED(SeedCipherService)와 같은 키·IV로 돌려 결과를 비교하는 용도.
 */
@Service
public class NativeSeedService {

    public String encrypt(String plainText, String keyBase64, String ivBase64) {
        try {
            byte[] key = Base64.getDecoder().decode(keyBase64);
            byte[] iv = Base64.getDecoder().decode(ivBase64);
            byte[] cipherText = SeedNative.encryptCbcPkcs7(key, iv, plainText.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(cipherText);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Native SEED 암호화 실패: " + e.getMessage(), e);
        }
    }

    public String decrypt(String cipherTextBase64, String keyBase64, String ivBase64) {
        try {
            byte[] key = Base64.getDecoder().decode(keyBase64);
            byte[] iv = Base64.getDecoder().decode(ivBase64);
            byte[] cipherText = Base64.getDecoder().decode(cipherTextBase64);
            byte[] plainText = SeedNative.decryptCbcPkcs7(key, iv, cipherText);
            return new String(plainText, StandardCharsets.UTF_8);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("Native SEED 복호화 실패(키·IV·암호문을 확인하세요): " + e.getMessage(), e);
        }
    }
}
