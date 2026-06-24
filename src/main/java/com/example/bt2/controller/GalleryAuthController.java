package com.example.bt2.controller;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bt2.dto.AuthResponse;
import com.example.bt2.dto.LoginRequest;
import com.example.bt2.dto.MessageResponse;
import com.example.bt2.dto.RefreshTokenRequest;
import com.example.bt2.service.GalleryAuthService;

@RestController
@RequestMapping("/api/gallery/auth")
@RequiredArgsConstructor
public class GalleryAuthController {
    private final GalleryAuthService galleryAuthService;

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest request) {
        return galleryAuthService.login(request);
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@RequestBody RefreshTokenRequest request) {
        return galleryAuthService.refresh(request);
    }

    @PostMapping("/logout")
    public MessageResponse logout() {
        return galleryAuthService.logout();
    }
}
