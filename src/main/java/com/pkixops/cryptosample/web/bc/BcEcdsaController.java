package com.pkixops.cryptosample.web.bc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pkixops.cryptosample.bc.BcEcdsaService;

@Controller
public class BcEcdsaController {

    private final BcEcdsaService bcEcdsaService;

    public BcEcdsaController(BcEcdsaService bcEcdsaService) {
        this.bcEcdsaService = bcEcdsaService;
    }

    @GetMapping("/bc/ecdsa")
    public String form(Model model) {
        model.addAttribute("curves", BcEcdsaService.CURVES);
        return "bc/ecdsa";
    }

    @PostMapping("/bc/ecdsa/generate-key")
    public String generateKey(@RequestParam(defaultValue = "brainpoolP256r1") String curve, Model model) {
        model.addAttribute("curves", BcEcdsaService.CURVES);
        model.addAttribute("curve", curve);
        try {
            model.addAttribute("keyPair", bcEcdsaService.generateKeyPair(curve));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "bc/ecdsa";
    }

    @PostMapping("/bc/ecdsa/sign")
    public String sign(@RequestParam String message, @RequestParam String privateKeyBase64, Model model) {
        model.addAttribute("curves", BcEcdsaService.CURVES);
        model.addAttribute("message", message);
        model.addAttribute("privateKeyBase64", privateKeyBase64);
        try {
            model.addAttribute("signature", bcEcdsaService.sign(message, privateKeyBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "bc/ecdsa";
    }

    @PostMapping("/bc/ecdsa/verify")
    public String verify(@RequestParam String verifyMessage, @RequestParam String signatureBase64,
                          @RequestParam String publicKeyBase64, Model model) {
        model.addAttribute("curves", BcEcdsaService.CURVES);
        model.addAttribute("verifyMessage", verifyMessage);
        model.addAttribute("signatureBase64", signatureBase64);
        model.addAttribute("publicKeyBase64", publicKeyBase64);
        try {
            model.addAttribute("verifyResult", bcEcdsaService.verify(verifyMessage, signatureBase64, publicKeyBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "bc/ecdsa";
    }
}
