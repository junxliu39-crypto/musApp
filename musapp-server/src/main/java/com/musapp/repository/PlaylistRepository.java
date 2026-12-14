package com.musapp.repository;

import com.musapp.entity.Playlist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlaylistRepository extends JpaRepository<Playlist, Long> {

    Page<Playlist> findByUserId(Long userId, Pageable pageable);

    Page<Playlist> findByIsPublicTrue(Pageable pageable);

    @Query("SELECT p FROM Playlist p WHERE p.isPublic = true AND " +
           "LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Playlist> searchPublicPlaylists(@Param("keyword") String keyword, Pageable pageable);

    List<Playlist> findTop10ByIsPublicTrueOrderByCreatedAtDesc();
}
