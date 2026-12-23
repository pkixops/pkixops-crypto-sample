package com.pkixops.cryptosample.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pkixops.cryptosample.crypto.EcdsaService;

@Controller
public class EcdsaController {

    private final EcdsaService ecdsaService;

    public EcdsaController(EcdsaService ecdsaService) {
        this.ecdsaService = ecdsaService;
    }

    @GetMapping("/ecdsa")
    public String form(Model model) {
        model.addAttribute("curves", EcdsaService.CURVES);
        return "ecdsa";
    }

    @PostMapping("/ecdsa/generate-key")
    public String generateKey(@RequestParam(defaultValue = "secp256r1") String curve, Model model) {
        model.addAttribute("curves", EcdsaService.CURVES);
        model.addAttribute("curve", curve);
        try {
            model.addAttribute("keyPair", ecdsaService.generateKeyPair(curve));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "ecdsa";
    }

    @PostMapping("/ecdsa/sign")
    public String sign(@RequestParam String message, @RequestParam String privateKeyBase64, Model model) {
        model.addAttribute("curves", EcdsaService.CURVES);
        model.addAttribute("message", message);
        model.addAttribute("privateKeyBase64", privateKeyBase64);
        try {
            model.addAttribute("signature", ecdsaService.sign(message, privateKeyBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "ecdsa";
    }

    @PostMapping("/ecdsa/verify")
    public String verify(@RequestParam String verifyMessage, @RequestParam String signatureBase64,
                          @RequestParam String publicKeyBase64, Model model) {
        model.addAttribute("curves", EcdsaService.CURVES);
        model.addAttribute("verifyMessage", verifyMessage);
        model.addAttribute("signatureBase64", signatureBase64);
        model.addAttribute("publicKeyBase64", publicKeyBase64);
        try {
            model.addAttribute("verifyResult", ecdsaService.verify(verifyMessage, signatureBase64, publicKeyBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "ecdsa";
    }
}
