package com.musapp.controller;

import com.musapp.dto.*;
import com.musapp.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final SongService songService;
    private final ArtistService artistService;
    private final PlaylistService playlistService;

    // Song Management
    @PostMapping("/songs")
    public ResponseEntity<ApiResponse<SongDto>> uploadSong(@Valid @ModelAttribute SongUploadRequest request) throws IOException {
        return ResponseEntity.ok(ApiResponse.success("Song uploaded", songService.uploadSong(request)));
    }

    @PutMapping("/songs/{id}")
    public ResponseEntity<ApiResponse<SongDto>> updateSong(@PathVariable Long id, @Valid @RequestBody SongUploadRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Song updated", songService.updateSong(id, request)));
    }

    @DeleteMapping("/songs/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSong(@PathVariable Long id) {
        songService.deleteSong(id);
        return ResponseEntity.ok(ApiResponse.success("Song deleted", null));
    }

    // Artist Management
    @PostMapping("/artists")
    public ResponseEntity<ApiResponse<ArtistDto>> createArtist(@RequestBody CreateArtistRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Artist created", artistService.createArtist(request.getName(), request.getBio())));
    }

    @PutMapping("/artists/{id}")
    public ResponseEntity<ApiResponse<ArtistDto>> updateArtist(@PathVariable Long id, @RequestBody UpdateArtistRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Artist updated", artistService.updateArtist(id, request.getName(), request.getBio(), request.getAvatarUrl())));
    }

    @DeleteMapping("/artists/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteArtist(@PathVariable Long id) {
        artistService.deleteArtist(id);
        return ResponseEntity.ok(ApiResponse.success("Artist deleted", null));
    }

    @GetMapping("/artists")
    public ResponseEntity<ApiResponse<PageResponse<ArtistDto>>> listArtists(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return ResponseEntity.ok(ApiResponse.success(artistService.listArtists(pageable)));
    }

    // Request DTOs for admin
    @lombok.Data
    public static class CreateArtistRequest {
        private String name;
        private String bio;
    }

    @lombok.Data
    public static class UpdateArtistRequest {
        private String name;
        private String bio;
        private String avatarUrl;
    }
}
