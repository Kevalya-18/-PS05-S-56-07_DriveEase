package com.driveease.user.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/protected")
public class ProtectedController {

    @GetMapping("/hello")
    public String protectedHello(Authentication authentication) {

        return "Hello " + authentication.getName()
                + ". Your JWT is valid and you are authenticated.";
    }
}