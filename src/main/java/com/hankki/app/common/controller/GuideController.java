package com.hankki.app.common.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class GuideController {
    @GetMapping("/guide")
    public String index(Model model) {
        model.addAttribute("activeMenu", "guide");
        return "guide/index";
    }
}
