package com.pkixops.cryptosample.bc;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

import org.springframework.stereotype.Service;

/** RIPEMD160·Whirlpool — 둘 다 JDK 기본 provider에는 없고 BouncyCastle에만 있는 해시 알고리즘. */
@Service
public class BcHashService {

    public static final List<String> ALGORITHMS = List.of("RIPEMD160", "Whirlpool");

    public record DigestResult(String hex, String base64) {}

    public DigestResult digest(String algorithm, String text) {
        try {
            MessageDigest md = MessageDigest.getInstance(algorithm, BcProviderConfig.PROVIDER);
            byte[] hash = md.digest(text.getBytes(StandardCharsets.UTF_8));
            return new DigestResult(HexFormat.of().formatHex(hash), Base64.getEncoder().encodeToString(hash));
        } catch (GeneralSecurityException e) {
            throw new IllegalArgumentException("지원하지 않는 다이제스트 알고리즘입니다: " + algorithm, e);
        }
    }
}
