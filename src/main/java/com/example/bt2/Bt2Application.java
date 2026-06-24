package com.example.bt2;

import java.util.Set;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.bt2.entity.Account;
import com.example.bt2.entity.Artwork;
import com.example.bt2.entity.Role;
import com.example.bt2.repository.AccountRepository;
import com.example.bt2.repository.ArtworkRepository;
import com.example.bt2.repository.RoleRepository;

@SpringBootApplication
public class Bt2Application {
    public static void main(String[] args) {
        SpringApplication.run(Bt2Application.class, args);
    }

    @Bean
    CommandLineRunner seedData(RoleRepository roleRepository, AccountRepository accountRepository, ArtworkRepository artworkRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (roleRepository.count() == 0) {
                roleRepository.save(Role.builder().roleName("ROLE_ADMIN").build());
                roleRepository.save(Role.builder().roleName("ROLE_ARTIST").build());
            }
            if (accountRepository.count() == 0) {
                Role adminRole = roleRepository.findByRoleName("ROLE_ADMIN").orElseThrow();
                Role artistRole = roleRepository.findByRoleName("ROLE_ARTIST").orElseThrow();

                Account curator = accountRepository.save(Account.builder()
                        .username("curator")
                        .password(passwordEncoder.encode("123456"))
                        .active(true)
                        .roles(Set.of(adminRole))
                        .build());
                Account artist1 = accountRepository.save(Account.builder()
                        .username("artist1")
                        .password(passwordEncoder.encode("123456"))
                        .active(true)
                        .roles(Set.of(artistRole))
                        .build());
                Account artist2 = accountRepository.save(Account.builder()
                        .username("artist2")
                        .password(passwordEncoder.encode("123456"))
                        .active(true)
                        .roles(Set.of(artistRole))
                        .build());

                artworkRepository.save(Artwork.builder().title("Bình minh trên vịnh").description("Tác phẩm công khai").published(true).owner(artist1).build());
                artworkRepository.save(Artwork.builder().title("Phác thảo riêng của artist1").description("Chưa xuất bản").published(false).owner(artist1).build());
                artworkRepository.save(Artwork.builder().title("Tác phẩm bí mật của artist2").description("Chưa xuất bản").published(false).owner(artist2).build());
                artworkRepository.save(Artwork.builder().title("Triển lãm mùa thu").description("Tác phẩm công khai").published(true).owner(artist2).build());
            }
        };
    }
}
