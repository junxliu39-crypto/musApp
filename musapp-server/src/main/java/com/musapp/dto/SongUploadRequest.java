package com.musapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class SongUploadRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotNull(message = "Artist ID is required")
    private Long artistId;

    private Long albumId;

    private String lyrics;

    @NotNull(message = "Audio file is required")
    private MultipartFile audioFile;

    private MultipartFile coverFile;
}
