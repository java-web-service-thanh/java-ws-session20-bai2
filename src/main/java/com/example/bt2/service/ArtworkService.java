package com.example.bt2.service;

import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.bt2.dto.ArtworkDto;
import com.example.bt2.entity.Account;
import com.example.bt2.repository.AccountRepository;
import com.example.bt2.repository.ArtworkRepository;

@Service
@RequiredArgsConstructor
public class ArtworkService {
    private final ArtworkRepository artworkRepository;
    private final AccountRepository accountRepository;

    public List<ArtworkDto> findVisibleArtworks() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        Account account = accountRepository.findByUsername(username).orElseThrow();
        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);

        return artworkRepository.findAll().stream()
                .filter(artwork -> isAdmin || artwork.isPublished() || artwork.getOwner().getId().equals(account.getId()))
                .map(artwork -> new ArtworkDto(
                        artwork.getId(),
                        artwork.getTitle(),
                        artwork.getDescription(),
                        artwork.isPublished(),
                        artwork.getOwner().getUsername()))
                .toList();
    }
}
