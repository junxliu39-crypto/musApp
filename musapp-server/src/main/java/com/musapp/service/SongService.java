package com.musapp.service;

import com.musapp.dto.*;
import com.musapp.entity.Album;
import com.musapp.entity.Artist;
import com.musapp.entity.Song;
import com.musapp.repository.AlbumRepository;
import com.musapp.repository.ArtistRepository;
import com.musapp.repository.SongRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SongService {

    private final SongRepository songRepository;
    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private final MinioService minioService;

    public PageResponse<SongDto> listSongs(Pageable pageable) {
        Page<Song> page = songRepository.findByStatus(1, pageable);
        return toPageResponse(page);
    }

    public PageResponse<SongDto> searchSongs(String keyword, Pageable pageable) {
        Page<Song> page = songRepository.searchByKeyword(keyword, pageable);
        return toPageResponse(page);
    }

    public SongDto getSong(Long id) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Song not found"));
        return toDto(song);
    }

    public String getStreamUrl(Long id) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Song not found"));
        return minioService.getPresignedUrl(song.getFileKey());
    }

    @Transactional
    public SongDto uploadSong(SongUploadRequest request) throws IOException {
        Artist artist = artistRepository.findById(request.getArtistId())
                .orElseThrow(() -> new RuntimeException("Artist not found"));

        Album album = null;
        if (request.getAlbumId() != null) {
            album = albumRepository.findById(request.getAlbumId())
                    .orElseThrow(() -> new RuntimeException("Album not found"));
        }

        // Upload audio file to MinIO
        String audioKey = minioService.uploadFile(
                request.getAudioFile().getInputStream(),
                request.getAudioFile().getOriginalFilename(),
                request.getAudioFile().getContentType(),
                "audio"
        );

        // Upload cover if provided
        String coverUrl = null;
        if (request.getCoverFile() != null && !request.getCoverFile().isEmpty()) {
            coverUrl = minioService.uploadFile(request.getCoverFile(), "covers");
        }

        Song song = Song.builder()
                .title(request.getTitle())
                .artist(artist)
                .album(album)
                .duration(0) // TODO: Extract duration from audio file
                .fileKey(audioKey)
                .coverUrl(coverUrl)
                .lyrics(request.getLyrics())
                .playCount(0L)
                .status(1)
                .build();

        songRepository.save(song);
        return toDto(song);
    }

    @Transactional
    public SongDto updateSong(Long id, SongUploadRequest request) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Song not found"));

        Artist artist = artistRepository.findById(request.getArtistId())
                .orElseThrow(() -> new RuntimeException("Artist not found"));

        song.setTitle(request.getTitle());
        song.setArtist(artist);
        song.setLyrics(request.getLyrics());

        if (request.getAlbumId() != null) {
            Album album = albumRepository.findById(request.getAlbumId())
                    .orElseThrow(() -> new RuntimeException("Album not found"));
            song.setAlbum(album);
        }

        songRepository.save(song);
        return toDto(song);
    }

    @Transactional
    public void deleteSong(Long id) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Song not found"));
        song.setStatus(0); // Soft delete
        songRepository.save(song);
    }

    @Transactional
    public void incrementPlayCount(Long id) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Song not found"));
        song.setPlayCount(song.getPlayCount() + 1);
        songRepository.save(song);
    }

    public List<SongDto> getTopSongs() {
        return songRepository.findTop10ByStatusOrderByPlayCountDesc(1)
                .stream()
                .map(this::toDto)
                .toList();
    }

    public PageResponse<SongDto> getNewSongs(Pageable pageable) {
        Page<Song> page = songRepository.findNewSongs(pageable);
        return toPageResponse(page);
    }

    private SongDto toDto(Song song) {
        return SongDto.builder()
                .id(song.getId())
                .title(song.getTitle())
                .artistName(song.getArtist().getName())
                .artistId(song.getArtist().getId())
                .albumTitle(song.getAlbum() != null ? song.getAlbum().getTitle() : null)
                .albumId(song.getAlbum() != null ? song.getAlbum().getId() : null)
                .duration(song.getDuration())
                .coverUrl(song.getCoverUrl())
                .lyrics(song.getLyrics())
                .playCount(song.getPlayCount())
                .createdAt(song.getCreatedAt())
                .build();
    }

    private PageResponse<SongDto> toPageResponse(Page<Song> page) {
        return PageResponse.<SongDto>builder()
                .content(page.getContent().stream().map(this::toDto).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }
}
