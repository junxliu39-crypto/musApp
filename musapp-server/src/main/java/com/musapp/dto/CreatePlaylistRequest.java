package com.musapp.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreatePlaylistRequest {

    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    private String coverUrl;

    private Boolean isPublic;
}
