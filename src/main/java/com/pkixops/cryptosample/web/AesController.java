package com.pkixops.cryptosample.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pkixops.cryptosample.crypto.AesService;

@Controller
public class AesController {

    private final AesService aesService;

    public AesController(AesService aesService) {
        this.aesService = aesService;
    }

    @GetMapping("/aes")
    public String form(Model model) {
        model.addAttribute("keyBitsOptions", AesService.KEY_BITS);
        return "aes";
    }

    @PostMapping("/aes/generate-key")
    public String generateKey(@RequestParam(defaultValue = "256") int keyBits, Model model) {
        model.addAttribute("keyBitsOptions", AesService.KEY_BITS);
        model.addAttribute("keyBits", keyBits);
        model.addAttribute("generatedKey", aesService.generateKey(keyBits));
        return "aes";
    }

    @PostMapping("/aes/encrypt")
    public String encrypt(@RequestParam String plainText, @RequestParam String keyBase64, Model model) {
        model.addAttribute("keyBitsOptions", AesService.KEY_BITS);
        model.addAttribute("plainText", plainText);
        model.addAttribute("keyBase64", keyBase64);
        try {
            model.addAttribute("encrypted", aesService.encrypt(plainText, keyBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "aes";
    }

    @PostMapping("/aes/decrypt")
    public String decrypt(@RequestParam String ivBase64, @RequestParam String cipherTextBase64,
                           @RequestParam String keyBase64, Model model) {
        model.addAttribute("keyBitsOptions", AesService.KEY_BITS);
        model.addAttribute("ivBase64", ivBase64);
        model.addAttribute("cipherTextBase64", cipherTextBase64);
        model.addAttribute("keyBase64", keyBase64);
        try {
            model.addAttribute("decrypted", aesService.decrypt(ivBase64, cipherTextBase64, keyBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "aes";
    }
}
