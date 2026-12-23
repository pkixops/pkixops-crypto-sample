package com.pkixops.cryptosample.web.bc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pkixops.cryptosample.bc.ElGamalService;

@Controller
public class ElGamalController {

    private final ElGamalService elGamalService;

    public ElGamalController(ElGamalService elGamalService) {
        this.elGamalService = elGamalService;
    }

    @GetMapping("/bc/elgamal")
    public String form(Model model) {
        model.addAttribute("keyBitsOptions", ElGamalService.KEY_BITS);
        return "bc/elgamal";
    }

    @PostMapping("/bc/elgamal/generate-key")
    public String generateKey(@RequestParam(defaultValue = "256") int keyBits, Model model) {
        model.addAttribute("keyBitsOptions", ElGamalService.KEY_BITS);
        model.addAttribute("keyBits", keyBits);
        model.addAttribute("keyPair", elGamalService.generateKeyPair(keyBits));
        return "bc/elgamal";
    }

    @PostMapping("/bc/elgamal/encrypt")
    public String encrypt(@RequestParam String plainText, @RequestParam String publicKeyBase64, Model model) {
        model.addAttribute("keyBitsOptions", ElGamalService.KEY_BITS);
        model.addAttribute("plainText", plainText);
        model.addAttribute("publicKeyBase64", publicKeyBase64);
        try {
            model.addAttribute("cipherTextBase64", elGamalService.encrypt(plainText, publicKeyBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "bc/elgamal";
    }

    @PostMapping("/bc/elgamal/decrypt")
    public String decrypt(@RequestParam String cipherTextBase64, @RequestParam String privateKeyBase64,
                           Model model) {
        model.addAttribute("keyBitsOptions", ElGamalService.KEY_BITS);
        // encrypt 결과칸과 model 속성명이 겹치면 복호화만 했는데도 암호화 결과칸이 같이 뜬다(RSA 페이지에서 겪은 버그) — 분리
        model.addAttribute("decryptCipherTextBase64", cipherTextBase64);
        model.addAttribute("privateKeyBase64", privateKeyBase64);
        try {
            model.addAttribute("decrypted", elGamalService.decrypt(cipherTextBase64, privateKeyBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "bc/elgamal";
    }
}
