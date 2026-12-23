package com.pkixops.cryptosample.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pkixops.cryptosample.crypto.RsaService;

@Controller
public class RsaController {

    private final RsaService rsaService;

    public RsaController(RsaService rsaService) {
        this.rsaService = rsaService;
    }

    @GetMapping("/rsa")
    public String form(Model model) {
        model.addAttribute("keyBitsOptions", RsaService.KEY_BITS);
        return "rsa";
    }

    @PostMapping("/rsa/generate-key")
    public String generateKey(@RequestParam(defaultValue = "2048") int keyBits, Model model) {
        model.addAttribute("keyBitsOptions", RsaService.KEY_BITS);
        model.addAttribute("keyBits", keyBits);
        model.addAttribute("keyPair", rsaService.generateKeyPair(keyBits));
        return "rsa";
    }

    @PostMapping("/rsa/encrypt")
    public String encrypt(@RequestParam String plainText, @RequestParam String publicKeyBase64, Model model) {
        model.addAttribute("keyBitsOptions", RsaService.KEY_BITS);
        model.addAttribute("plainText", plainText);
        model.addAttribute("publicKeyBase64", publicKeyBase64);
        try {
            model.addAttribute("cipherTextBase64", rsaService.encrypt(plainText, publicKeyBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "rsa";
    }

    @PostMapping("/rsa/decrypt")
    public String decrypt(@RequestParam String cipherTextBase64, @RequestParam String privateKeyBase64,
                           Model model) {
        model.addAttribute("keyBitsOptions", RsaService.KEY_BITS);
        // encrypt 결과칸과 model 속성명이 겹치면 복호화만 했는데도 암호화 결과칸이 같이 떠서 decryptCipherTextBase64로 분리
        model.addAttribute("decryptCipherTextBase64", cipherTextBase64);
        model.addAttribute("privateKeyBase64", privateKeyBase64);
        try {
            model.addAttribute("decrypted", rsaService.decrypt(cipherTextBase64, privateKeyBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "rsa";
    }
}
