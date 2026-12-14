package com.musapp.controller;

import com.musapp.dto.*;
import com.musapp.service.PlaylistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
public class PlaylistController {

    private final PlaylistService playlistService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<PlaylistDto>>> getMyPlaylists(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ApiResponse.success(
                playlistService.getUserPlaylists(authentication.getName(), pageable)));
    }

    @GetMapping("/public")
    public ResponseEntity<ApiResponse<PageResponse<PlaylistDto>>> getPublicPlaylists(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ApiResponse.success(
                playlistService.getPublicPlaylists(pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PlaylistDto>> getPlaylist(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(playlistService.getPlaylist(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PlaylistDto>> createPlaylist(
            Authentication authentication,
            @Valid @RequestBody CreatePlaylistRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Playlist created",
                playlistService.createPlaylist(authentication.getName(), request)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<PlaylistDto>> updatePlaylist(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody CreatePlaylistRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Playlist updated",
                playlistService.updatePlaylist(id, request, authentication.getName())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePlaylist(
            Authentication authentication,
            @PathVariable Long id) {
        playlistService.deletePlaylist(id, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Playlist deleted", null));
    }

    @PostMapping("/{id}/songs/{songId}")
    public ResponseEntity<ApiResponse<Void>> addSong(
            Authentication authentication,
            @PathVariable Long id,
            @PathVariable Long songId) {
        playlistService.addSongToPlaylist(id, songId, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Song added to playlist", null));
    }

    @DeleteMapping("/{id}/songs/{songId}")
    public ResponseEntity<ApiResponse<Void>> removeSong(
            Authentication authentication,
            @PathVariable Long id,
            @PathVariable Long songId) {
        playlistService.removeSongFromPlaylist(id, songId, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Song removed from playlist", null));
    }
}
