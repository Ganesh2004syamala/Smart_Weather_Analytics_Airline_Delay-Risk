package com.example.demo.controller;

import com.example.demo.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
public class PageController {

    private final UserRepository userRepository;

    public PageController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public String home(Principal principal, Model model) {
        if (principal != null) {
            String email = principal.getName();
            String displayName = userRepository.findByEmail(email)
                    .map(u -> u.getName())
                    .orElse(email);
            model.addAttribute("userName", displayName);
            model.addAttribute("userEmail", email);
        }
        return "index";
    }
}