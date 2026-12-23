package com.pkixops.cryptosample.web.bc;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.pkixops.cryptosample.bc.BcHashService;

@Controller
public class BcHashController {

    private final BcHashService bcHashService;

    public BcHashController(BcHashService bcHashService) {
        this.bcHashService = bcHashService;
    }

    @GetMapping("/bc/hash")
    public String form(Model model) {
        model.addAttribute("algorithms", BcHashService.ALGORITHMS);
        return "bc/hash";
    }

    @PostMapping("/bc/hash/digest")
    public String digest(@RequestParam String text,
                          @RequestParam(defaultValue = "RIPEMD160") String algorithm,
                          Model model) {
        model.addAttribute("algorithms", BcHashService.ALGORITHMS);
        model.addAttribute("text", text);
        model.addAttribute("algorithm", algorithm);
        try {
            model.addAttribute("result", bcHashService.digest(algorithm, text));
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "bc/hash";
    }
}
