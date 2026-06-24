package com.example.bt2.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bt2.dto.ArtworkDto;
import com.example.bt2.service.ArtworkService;

@RestController
@RequestMapping("/api/gallery/artworks")
@RequiredArgsConstructor
public class ArtworkController {
    private final ArtworkService artworkService;

    @GetMapping
    public List<ArtworkDto> findVisibleArtworks() {
        return artworkService.findVisibleArtworks();
    }
}
