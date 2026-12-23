package com.pkixops.cryptosample.crypto;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class ShaService {

    public static final List<String> ALGORITHMS = List.of("SHA-1", "SHA-256", "SHA-384", "SHA-512");

    public record DigestResult(String hex, String base64) {}

    public DigestResult digest(String algorithm, String text) {
        try {
            MessageDigest md = MessageDigest.getInstance(algorithm);
            byte[] hash = md.digest(text.getBytes(StandardCharsets.UTF_8));
            return new DigestResult(HexFormat.of().formatHex(hash), Base64.getEncoder().encodeToString(hash));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException("지원하지 않는 다이제스트 알고리즘입니다: " + algorithm, e);
        }
    }
}
