package com.pkixops.cryptosample.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pkixops.cryptosample.crypto.ShaService;

@Controller
public class ShaController {

    private final ShaService shaService;

    public ShaController(ShaService shaService) {
        this.shaService = shaService;
    }

    @GetMapping("/sha")
    public String form(Model model) {
        model.addAttribute("algorithms", ShaService.ALGORITHMS);
        return "sha";
    }

    @PostMapping("/sha/digest")
    public String digest(@RequestParam String text,
                          @RequestParam(defaultValue = "SHA-256") String algorithm,
                          Model model) {
        model.addAttribute("algorithms", ShaService.ALGORITHMS);
        model.addAttribute("text", text);
        model.addAttribute("algorithm", algorithm);
        try {
            model.addAttribute("result", shaService.digest(algorithm, text));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "sha";
    }
}
