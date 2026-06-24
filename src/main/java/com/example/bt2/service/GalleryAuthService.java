package com.example.bt2.service;

import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.bt2.dto.AuthResponse;
import com.example.bt2.dto.LoginRequest;
import com.example.bt2.dto.MessageResponse;
import com.example.bt2.dto.RefreshTokenRequest;
import com.example.bt2.entity.Account;
import com.example.bt2.entity.TokenSession;
import com.example.bt2.repository.AccountRepository;
import com.example.bt2.repository.TokenSessionRepository;
import com.example.bt2.security.JwtService;

@Service
@RequiredArgsConstructor
public class GalleryAuthService {
    private final AuthenticationManager authenticationManager;
    private final AccountRepository accountRepository;
    private final TokenSessionRepository tokenSessionRepository;
    private final JwtService jwtService;

    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        } catch (BadCredentialsException ex) {
            throw new IllegalArgumentException("Sai tên đăng nhập hoặc mật khẩu");
        }
        Account account = accountRepository.findByUsername(request.username()).orElseThrow();
        revokeAll(account);
        TokenSession session = tokenSessionRepository.save(TokenSession.builder()
                .refreshTokenValue("pending")
                .revoked(false)
                .expired(false)
                .account(account)
                .createdAt(LocalDateTime.now())
                .build());
        String accessToken = jwtService.generateAccessToken(account, session.getId());
        String refreshToken = jwtService.generateRefreshToken(account, session.getId());
        session.setRefreshTokenValue(refreshToken);
        tokenSessionRepository.save(session);
        return new AuthResponse(accessToken, refreshToken, "Đăng nhập thành công");
    }

    public AuthResponse refresh(RefreshTokenRequest request) {
        String username = jwtService.extractUsername(request.refreshToken());
        Long sessionId = jwtService.extractSessionId(request.refreshToken());
        Account account = accountRepository.findByUsername(username).orElseThrow();
        TokenSession session = tokenSessionRepository.findById(sessionId)
                .filter(item -> !item.isRevoked() && !item.isExpired())
                .filter(item -> item.getRefreshTokenValue().equals(request.refreshToken()))
                .orElseThrow(() -> new IllegalArgumentException("Refresh Token không hợp lệ"));
        if (!jwtService.isTokenValid(request.refreshToken(), account)) {
            session.setExpired(true);
            tokenSessionRepository.save(session);
            throw new IllegalArgumentException("Refresh Token đã hết hạn");
        }
        String accessToken = jwtService.generateAccessToken(account, session.getId());
        return new AuthResponse(accessToken, request.refreshToken(), "Cấp mới Access Token thành công");
    }

    public MessageResponse logout() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            Account account = accountRepository.findByUsername(authentication.getName()).orElseThrow();
            revokeAll(account);
        }
        SecurityContextHolder.clearContext();
        return new MessageResponse("Đăng xuất thành công");
    }

    private void revokeAll(Account account) {
        List<TokenSession> sessions = tokenSessionRepository.findAllByAccountIdAndRevokedFalseAndExpiredFalse(account.getId());
        sessions.stream().forEach(session -> {
            session.setRevoked(true);
            session.setExpired(true);
        });
        tokenSessionRepository.saveAll(sessions);
    }
}
