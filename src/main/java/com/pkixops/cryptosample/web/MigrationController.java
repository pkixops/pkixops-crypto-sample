package com.pkixops.cryptosample.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MigrationController {

    @GetMapping("/migration")
    public String page() {
        return "migration";
    }
}
