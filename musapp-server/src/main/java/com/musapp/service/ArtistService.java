package com.musapp.service;

import com.musapp.dto.*;
import com.musapp.entity.Artist;
import com.musapp.repository.ArtistRepository;
import com.musapp.repository.SongRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtistService {

    private final ArtistRepository artistRepository;
    private final SongRepository songRepository;

    public PageResponse<ArtistDto> listArtists(Pageable pageable) {
        Page<Artist> page = artistRepository.findAll(pageable);
        return toPageResponse(page);
    }

    public PageResponse<ArtistDto> searchArtists(String keyword, Pageable pageable) {
        Page<Artist> page = artistRepository.searchByKeyword(keyword, pageable);
        return toPageResponse(page);
    }

    public ArtistDto getArtist(Long id) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Artist not found"));
        return toDto(artist);
    }

    @Transactional
    public ArtistDto createArtist(String name, String bio) {
        Artist artist = Artist.builder()
                .name(name)
                .bio(bio)
                .build();
        artistRepository.save(artist);
        return toDto(artist);
    }

    @Transactional
    public ArtistDto updateArtist(Long id, String name, String bio, String avatarUrl) {
        Artist artist = artistRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Artist not found"));
        if (name != null) artist.setName(name);
        if (bio != null) artist.setBio(bio);
        if (avatarUrl != null) artist.setAvatarUrl(avatarUrl);
        artistRepository.save(artist);
        return toDto(artist);
    }

    @Transactional
    public void deleteArtist(Long id) {
        artistRepository.deleteById(id);
    }

    public List<ArtistDto> getTopArtists() {
        return artistRepository.findTop10ByOrderByNameAsc()
                .stream()
                .map(this::toDto)
                .toList();
    }

    private ArtistDto toDto(Artist artist) {
        long songCount = songRepository.findByArtistId(artist.getId(), Pageable.unpaged()).getTotalElements();
        return ArtistDto.builder()
                .id(artist.getId())
                .name(artist.getName())
                .avatarUrl(artist.getAvatarUrl())
                .bio(artist.getBio())
                .songCount((int) songCount)
                .albumCount(artist.getAlbums().size())
                .build();
    }

    private PageResponse<ArtistDto> toPageResponse(Page<Artist> page) {
        return PageResponse.<ArtistDto>builder()
                .content(page.getContent().stream().map(this::toDto).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }
}
