package com.pkixops.cryptosample.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pkixops.cryptosample.crypto.Base64Service;

@Controller
public class Base64Controller {

    private final Base64Service base64Service;

    public Base64Controller(Base64Service base64Service) {
        this.base64Service = base64Service;
    }

    @GetMapping("/base64")
    public String form() {
        return "base64";
    }

    @PostMapping("/base64/encode")
    public String encode(@RequestParam String plainText,
                         @RequestParam(defaultValue = "false") boolean urlSafe,
                         Model model) {
        model.addAttribute("plainText", plainText);
        model.addAttribute("urlSafe", urlSafe);
        try {
            model.addAttribute("encoded", base64Service.encode(plainText, urlSafe));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "base64";
    }

    @PostMapping("/base64/decode")
    public String decode(@RequestParam String encodedText,
                          @RequestParam(defaultValue = "false") boolean urlSafe,
                          Model model) {
        model.addAttribute("encodedText", encodedText);
        model.addAttribute("urlSafe", urlSafe);
        try {
            model.addAttribute("decoded", base64Service.decode(encodedText, urlSafe));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "base64";
    }
}
