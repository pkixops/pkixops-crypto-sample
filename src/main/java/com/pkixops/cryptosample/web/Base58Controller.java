package com.pkixops.cryptosample.web;

import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pkixops.cryptosample.crypto.Base58Service;

@Controller
public class Base58Controller {

    private final Base58Service base58Service;

    public Base58Controller(Base58Service base58Service) {
        this.base58Service = base58Service;
    }

    @GetMapping("/base58")
    public String form() {
        return "base58";
    }

    @PostMapping("/base58/encode")
    public String encode(@RequestParam String plainText, Model model) {
        model.addAttribute("plainText", plainText);
        try {
            model.addAttribute("encoded", base58Service.encode(plainText.getBytes(StandardCharsets.UTF_8)));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "base58";
    }

    @PostMapping("/base58/decode")
    public String decode(@RequestParam String encodedText, Model model) {
        model.addAttribute("encodedText", encodedText);
        try {
            model.addAttribute("decoded", new String(base58Service.decode(encodedText), StandardCharsets.UTF_8));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "base58";
    }
}
