package com.pkixops.cryptosample.web.nativecore;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pkixops.cryptosample.bc.SeedCipherService;
import com.pkixops.cryptosample.nativecore.NativeSeedService;

/**
 * 같은 키·IV로 BouncyCastle SEED와 pkixops-crypto-core의 C/JNI SEED를 둘 다 돌려 결과를 비교한다.
 */
@Controller
public class NativeSeedCompareController {

    private final SeedCipherService bcSeedCipherService;
    private final NativeSeedService nativeSeedService;

    public NativeSeedCompareController(SeedCipherService bcSeedCipherService, NativeSeedService nativeSeedService) {
        this.bcSeedCipherService = bcSeedCipherService;
        this.nativeSeedService = nativeSeedService;
    }

    @GetMapping("/native/seed-compare")
    public String form() {
        return "nativecore/seed-compare";
    }

    @PostMapping("/native/seed-compare/generate-key")
    public String generateKey(Model model) {
        SeedCipherService.KeyAndIv keyAndIv = bcSeedCipherService.generateKeyAndIv();
        model.addAttribute("keyBase64", keyAndIv.keyBase64());
        model.addAttribute("ivBase64", keyAndIv.ivBase64());
        return "nativecore/seed-compare";
    }

    @PostMapping("/native/seed-compare/encrypt")
    public String encrypt(@RequestParam String plainText, @RequestParam String keyBase64,
                           @RequestParam String ivBase64, Model model) {
        model.addAttribute("plainText", plainText);
        model.addAttribute("keyBase64", keyBase64);
        model.addAttribute("ivBase64", ivBase64);
        try {
            String bcCipherTextBase64 = bcSeedCipherService.encryptWithIv(plainText, keyBase64, ivBase64);
            String nativeCipherTextBase64 = nativeSeedService.encrypt(plainText, keyBase64, ivBase64);
            model.addAttribute("bcCipherTextBase64", bcCipherTextBase64);
            model.addAttribute("nativeCipherTextBase64", nativeCipherTextBase64);
            model.addAttribute("encryptMatch", bcCipherTextBase64.equals(nativeCipherTextBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "nativecore/seed-compare";
    }

    @PostMapping("/native/seed-compare/decrypt")
    public String decrypt(@RequestParam String cipherTextBase64, @RequestParam String keyBase64,
                           @RequestParam String ivBase64, Model model) {
        model.addAttribute("cipherTextBase64", cipherTextBase64);
        model.addAttribute("keyBase64", keyBase64);
        model.addAttribute("ivBase64", ivBase64);
        try {
            String bcPlainText = bcSeedCipherService.decrypt(ivBase64, cipherTextBase64, keyBase64);
            String nativePlainText = nativeSeedService.decrypt(cipherTextBase64, keyBase64, ivBase64);
            model.addAttribute("bcPlainText", bcPlainText);
            model.addAttribute("nativePlainText", nativePlainText);
            model.addAttribute("decryptMatch", bcPlainText.equals(nativePlainText));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "nativecore/seed-compare";
    }
}
