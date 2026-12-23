package com.pkixops.cryptosample.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pkixops.cryptosample.crypto.HybridEncryptionService;
import com.pkixops.cryptosample.crypto.RsaService;

@Controller
public class HybridController {

    private final HybridEncryptionService hybridEncryptionService;
    private final RsaService rsaService;

    public HybridController(HybridEncryptionService hybridEncryptionService, RsaService rsaService) {
        this.hybridEncryptionService = hybridEncryptionService;
        this.rsaService = rsaService;
    }

    @GetMapping("/hybrid")
    public String form(Model model) {
        model.addAttribute("keyBitsOptions", RsaService.KEY_BITS);
        return "hybrid";
    }

    @PostMapping("/hybrid/generate-key")
    public String generateKey(@RequestParam(defaultValue = "2048") int keyBits, Model model) {
        model.addAttribute("keyBitsOptions", RsaService.KEY_BITS);
        model.addAttribute("keyBits", keyBits);
        model.addAttribute("keyPair", rsaService.generateKeyPair(keyBits));
        return "hybrid";
    }

    @PostMapping("/hybrid/encrypt")
    public String encrypt(@RequestParam String plainText, @RequestParam String publicKeyBase64, Model model) {
        model.addAttribute("keyBitsOptions", RsaService.KEY_BITS);
        model.addAttribute("plainText", plainText);
        model.addAttribute("publicKeyBase64", publicKeyBase64);
        try {
            model.addAttribute("encrypted", hybridEncryptionService.encrypt(plainText, publicKeyBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "hybrid";
    }

    @PostMapping("/hybrid/decrypt")
    public String decrypt(@RequestParam String encryptedKeyBase64, @RequestParam String ivBase64,
                           @RequestParam String cipherTextBase64, @RequestParam String privateKeyBase64,
                           Model model) {
        model.addAttribute("keyBitsOptions", RsaService.KEY_BITS);
        model.addAttribute("encryptedKeyBase64", encryptedKeyBase64);
        model.addAttribute("ivBase64", ivBase64);
        model.addAttribute("cipherTextBase64", cipherTextBase64);
        model.addAttribute("privateKeyBase64", privateKeyBase64);
        try {
            model.addAttribute("decrypted", hybridEncryptionService.decrypt(
                    encryptedKeyBase64, ivBase64, cipherTextBase64, privateKeyBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "hybrid";
    }
}
