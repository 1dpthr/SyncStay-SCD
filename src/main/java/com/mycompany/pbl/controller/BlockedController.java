package com.mycompany.pbl.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class BlockedController {

    @GetMapping("/blocked")
    public String blocked() {
        return "redirect:/login";
    }

    @PostMapping("/blocked/review-submit")
    public String submitHostelReview() {
        return "redirect:/login";
    }

    @PostMapping("/blocked/request")
    public String requestUnblock() {
        return "redirect:/login";
    }
}
