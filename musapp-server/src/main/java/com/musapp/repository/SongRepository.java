package com.musapp.repository;

import com.musapp.entity.Song;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SongRepository extends JpaRepository<Song, Long> {

    Page<Song> findByStatus(Integer status, Pageable pageable);

    @Query("SELECT s FROM Song s WHERE s.status = 1 AND " +
           "(LOWER(s.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.artist.name) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Song> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    Page<Song> findByArtistId(Long artistId, Pageable pageable);

    Page<Song> findByAlbumId(Long albumId, Pageable pageable);

    List<Song> findTop10ByStatusOrderByPlayCountDesc(Integer status);

    @Query("SELECT s FROM Song s WHERE s.status = 1 ORDER BY s.createdAt DESC")
    Page<Song> findNewSongs(Pageable pageable);

    long countByStatus(Integer status);
}
