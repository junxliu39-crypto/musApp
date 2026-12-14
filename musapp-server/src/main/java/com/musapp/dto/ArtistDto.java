package com.musapp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ArtistDto {

    private Long id;
    private String name;
    private String avatarUrl;
    private String bio;
    private Integer songCount;
    private Integer albumCount;
}
