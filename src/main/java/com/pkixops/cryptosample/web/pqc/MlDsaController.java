package com.pkixops.cryptosample.web.pqc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pkixops.cryptosample.pqc.MlDsaService;

@Controller
public class MlDsaController {

    private final MlDsaService mlDsaService;

    public MlDsaController(MlDsaService mlDsaService) {
        this.mlDsaService = mlDsaService;
    }

    @GetMapping("/pqc/mldsa")
    public String form(Model model) {
        model.addAttribute("parameterSets", MlDsaService.PARAMETER_SETS);
        return "pqc/mldsa";
    }

    @PostMapping("/pqc/mldsa/generate-key")
    public String generateKey(@RequestParam(defaultValue = "ML-DSA-65") String parameterSet, Model model) {
        model.addAttribute("parameterSets", MlDsaService.PARAMETER_SETS);
        model.addAttribute("parameterSet", parameterSet);
        try {
            model.addAttribute("keyPair", mlDsaService.generateKeyPair(parameterSet));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "pqc/mldsa";
    }

    @PostMapping("/pqc/mldsa/sign")
    public String sign(@RequestParam String message, @RequestParam String privateKeyBase64, Model model) {
        model.addAttribute("parameterSets", MlDsaService.PARAMETER_SETS);
        model.addAttribute("message", message);
        model.addAttribute("privateKeyBase64", privateKeyBase64);
        try {
            model.addAttribute("signature", mlDsaService.sign(message, privateKeyBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "pqc/mldsa";
    }

    @PostMapping("/pqc/mldsa/verify")
    public String verify(@RequestParam String verifyMessage, @RequestParam String signatureBase64,
                          @RequestParam String publicKeyBase64, Model model) {
        model.addAttribute("parameterSets", MlDsaService.PARAMETER_SETS);
        model.addAttribute("verifyMessage", verifyMessage);
        model.addAttribute("signatureBase64", signatureBase64);
        model.addAttribute("publicKeyBase64", publicKeyBase64);
        try {
            model.addAttribute("verifyResult", mlDsaService.verify(verifyMessage, signatureBase64, publicKeyBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "pqc/mldsa";
    }
}
