package com.musapp.controller;

import com.musapp.dto.*;
import com.musapp.service.SongService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/songs")
@RequiredArgsConstructor
public class SongController {

    private final SongService songService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<SongDto>>> listSongs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        return ResponseEntity.ok(ApiResponse.success(songService.listSongs(pageable)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<SongDto>>> searchSongs(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ApiResponse.success(songService.searchSongs(keyword, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<SongDto>> getSong(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(songService.getSong(id)));
    }

    @GetMapping("/{id}/stream")
    public ResponseEntity<ApiResponse<String>> getStreamUrl(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(songService.getStreamUrl(id)));
    }

    @GetMapping("/top")
    public ResponseEntity<ApiResponse<List<SongDto>>> getTopSongs() {
        return ResponseEntity.ok(ApiResponse.success(songService.getTopSongs()));
    }

    @GetMapping("/new")
    public ResponseEntity<ApiResponse<PageResponse<SongDto>>> getNewSongs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ApiResponse.success(songService.getNewSongs(pageable)));
    }
}
