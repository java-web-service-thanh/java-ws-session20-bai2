package com.example.bt2.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.bt2.entity.TokenSession;

@Repository
public interface TokenSessionRepository extends JpaRepository<TokenSession, Long> {
    List<TokenSession> findAllByAccountIdAndRevokedFalseAndExpiredFalse(Long accountId);
}
