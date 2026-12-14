package com.musapp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SongDto {

    private Long id;
    private String title;
    private String artistName;
    private Long artistId;
    private String albumTitle;
    private Long albumId;
    private Integer duration;
    private String coverUrl;
    private String lyrics;
    private Long playCount;
    private LocalDateTime createdAt;
}
