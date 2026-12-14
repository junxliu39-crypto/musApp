package com.musapp.repository;

import com.musapp.entity.PlaylistSong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlaylistSongRepository extends JpaRepository<PlaylistSong, Long> {

    List<PlaylistSong> findByPlaylistIdOrderBySortOrderAsc(Long playlistId);

    Optional<PlaylistSong> findByPlaylistIdAndSongId(Long playlistId, Long songId);

    boolean existsByPlaylistIdAndSongId(Long playlistId, Long songId);

    @Query("SELECT MAX(ps.sortOrder) FROM PlaylistSong ps WHERE ps.playlist.id = :playlistId")
    Integer findMaxSortOrderByPlaylistId(@Param("playlistId") Long playlistId);

    void deleteByPlaylistIdAndSongId(Long playlistId, Long songId);
}
