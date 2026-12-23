package com.pkixops.cryptosample.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class U2lController {

    @GetMapping("/u2l")
    public String page() {
        return "u2l";
    }
}
