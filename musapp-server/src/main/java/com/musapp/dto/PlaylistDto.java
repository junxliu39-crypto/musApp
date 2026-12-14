package com.musapp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PlaylistDto {

    private Long id;
    private String title;
    private String description;
    private String coverUrl;
    private Boolean isPublic;
    private Integer songCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<SongDto> songs;
}
