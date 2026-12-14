package com.musapp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AlbumDto {

    private Long id;
    private String title;
    private String artistName;
    private Long artistId;
    private String coverUrl;
    private LocalDate releaseDate;
    private Integer songCount;
    private List<SongDto> songs;
}
