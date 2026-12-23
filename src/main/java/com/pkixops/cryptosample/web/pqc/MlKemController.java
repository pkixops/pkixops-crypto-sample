package com.pkixops.cryptosample.web.pqc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pkixops.cryptosample.pqc.MlKemService;

@Controller
public class MlKemController {

    private final MlKemService mlKemService;

    public MlKemController(MlKemService mlKemService) {
        this.mlKemService = mlKemService;
    }

    @GetMapping("/pqc/mlkem")
    public String form(Model model) {
        model.addAttribute("parameterSets", MlKemService.PARAMETER_SETS);
        return "pqc/mlkem";
    }

    @PostMapping("/pqc/mlkem/generate-key")
    public String generateKey(@RequestParam(defaultValue = "ML-KEM-768") String parameterSet, Model model) {
        model.addAttribute("parameterSets", MlKemService.PARAMETER_SETS);
        model.addAttribute("parameterSet", parameterSet);
        try {
            model.addAttribute("keyPair", mlKemService.generateKeyPair(parameterSet));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "pqc/mlkem";
    }

    @PostMapping("/pqc/mlkem/encapsulate")
    public String encapsulate(@RequestParam String publicKeyBase64, Model model) {
        model.addAttribute("parameterSets", MlKemService.PARAMETER_SETS);
        model.addAttribute("publicKeyBase64", publicKeyBase64);
        try {
            model.addAttribute("encapsulated", mlKemService.encapsulate(publicKeyBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "pqc/mlkem";
    }

    @PostMapping("/pqc/mlkem/decapsulate")
    public String decapsulate(@RequestParam String encapsulationBase64, @RequestParam String privateKeyBase64,
                               Model model) {
        model.addAttribute("parameterSets", MlKemService.PARAMETER_SETS);
        // encapsulate 결과칸과 model 속성명이 겹치면 역캡슐화만 했는데도 캡슐화 결과칸이 같이 뜬다(RSA 페이지에서 겪은 버그) — 분리
        model.addAttribute("decapEncapsulationBase64", encapsulationBase64);
        model.addAttribute("privateKeyBase64", privateKeyBase64);
        try {
            model.addAttribute("decapsulatedSecretBase64",
                    mlKemService.decapsulate(encapsulationBase64, privateKeyBase64));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "pqc/mlkem";
    }
}
