package com.musapp.controller;

import com.musapp.dto.*;
import com.musapp.service.ArtistService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/artists")
@RequiredArgsConstructor
public class ArtistController {

    private final ArtistService artistService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ArtistDto>>> listArtists(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return ResponseEntity.ok(ApiResponse.success(artistService.listArtists(pageable)));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<ArtistDto>>> searchArtists(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ApiResponse.success(artistService.searchArtists(keyword, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ArtistDto>> getArtist(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(artistService.getArtist(id)));
    }

    @GetMapping("/top")
    public ResponseEntity<ApiResponse<List<ArtistDto>>> getTopArtists() {
        return ResponseEntity.ok(ApiResponse.success(artistService.getTopArtists()));
    }
}
