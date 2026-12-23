package com.pkixops.cryptosample.crypto;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.stereotype.Service;

@Service
public class Base64Service {

    public String encode(String plainText, boolean urlSafe) {
        byte[] bytes = plainText.getBytes(StandardCharsets.UTF_8);
        Base64.Encoder encoder = urlSafe ? Base64.getUrlEncoder() : Base64.getEncoder();
        return encoder.encodeToString(bytes);
    }

    public String decode(String encoded, boolean urlSafe) {
        try {
            Base64.Decoder decoder = urlSafe ? Base64.getUrlDecoder() : Base64.getDecoder();
            return new String(decoder.decode(encoded), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("올바른 Base64 문자열이 아닙니다: " + e.getMessage(), e);
        }
    }
}
