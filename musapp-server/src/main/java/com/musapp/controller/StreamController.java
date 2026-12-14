package com.musapp.controller;

import com.musapp.entity.Song;
import com.musapp.repository.SongRepository;
import com.musapp.service.MinioService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;

@RestController
@RequiredArgsConstructor
public class StreamController {

    private final SongRepository songRepository;
    private final MinioService minioService;

    @GetMapping("/api/songs/{id}/play")
    public ResponseEntity<InputStreamResource> playSong(@PathVariable Long id) {
        Song song = songRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Song not found"));

        try {
            InputStream inputStream = minioService.getFile(song.getFileKey());

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, "audio/mpeg")
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                    .header("Accept-Ranges", "bytes")
                    .body(new InputStreamResource(inputStream));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}
