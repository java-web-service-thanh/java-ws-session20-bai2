package com.example.bt2.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.bt2.entity.Artwork;

@Repository
public interface ArtworkRepository extends JpaRepository<Artwork, Long> {
    @Override
    @EntityGraph(attributePaths = "owner")
    public List<Artwork> findAll();
}
