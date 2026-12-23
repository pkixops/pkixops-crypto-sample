package com.pkixops.cryptosample.web.bc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pkixops.cryptosample.bc.SeedCipherService;

@Controller
public class SeedController {

    private final SeedCipherService seedCipherService;

    public SeedController(SeedCipherService seedCipherService) {
        this.seedCipherService = seedCipherService;
    }

    @GetMapping("/bc/seed")
    public String form() {
        return "bc/seed";
    }

    @PostMapping("/bc/seed/generate-key")
    public String generateKey(Model model) {
        model.addAttribute("generatedKey", seedCipherService.generateKey());
        return "bc/seed";
    }

    @PostMapping("/bc/seed/encrypt")
    public String encrypt(@RequestParam String plainText, @RequestParam String keyBase64, Model model) {
        model.addAttribute("plainText", plainText);
        model.addAttribute("keyBase64", keyBase64);
        try {
            model.addAttribute("encrypted", seedCipherService.encrypt(plainText, keyBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "bc/seed";
    }

    @PostMapping("/bc/seed/decrypt")
    public String decrypt(@RequestParam String ivBase64, @RequestParam String cipherTextBase64,
                           @RequestParam String keyBase64, Model model) {
        model.addAttribute("ivBase64", ivBase64);
        model.addAttribute("cipherTextBase64", cipherTextBase64);
        model.addAttribute("keyBase64", keyBase64);
        try {
            model.addAttribute("decrypted", seedCipherService.decrypt(ivBase64, cipherTextBase64, keyBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "bc/seed";
    }
}
