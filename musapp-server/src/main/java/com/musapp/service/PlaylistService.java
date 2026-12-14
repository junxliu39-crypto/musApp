package com.musapp.service;

import com.musapp.dto.*;
import com.musapp.entity.Playlist;
import com.musapp.entity.PlaylistSong;
import com.musapp.entity.Song;
import com.musapp.entity.User;
import com.musapp.repository.PlaylistRepository;
import com.musapp.repository.PlaylistSongRepository;
import com.musapp.repository.SongRepository;
import com.musapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlaylistService {

    private final PlaylistRepository playlistRepository;
    private final PlaylistSongRepository playlistSongRepository;
    private final SongRepository songRepository;
    private final UserRepository userRepository;
    private final SongService songService;

    public PageResponse<PlaylistDto> getUserPlaylists(String username, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Page<Playlist> page = playlistRepository.findByUserId(user.getId(), pageable);
        return toPageResponse(page);
    }

    public PageResponse<PlaylistDto> getPublicPlaylists(Pageable pageable) {
        Page<Playlist> page = playlistRepository.findByIsPublicTrue(pageable);
        return toPageResponse(page);
    }

    public PlaylistDto getPlaylist(Long id) {
        Playlist playlist = playlistRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Playlist not found"));
        return toDto(playlist);
    }

    @Transactional
    public PlaylistDto createPlaylist(String username, CreatePlaylistRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Playlist playlist = Playlist.builder()
                .user(user)
                .title(request.getTitle())
                .description(request.getDescription())
                .coverUrl(request.getCoverUrl())
                .isPublic(request.getIsPublic() != null ? request.getIsPublic() : true)
                .build();

        playlistRepository.save(playlist);
        return toDto(playlist);
    }

    @Transactional
    public PlaylistDto updatePlaylist(Long id, CreatePlaylistRequest request, String username) {
        Playlist playlist = playlistRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Playlist not found"));

        if (!playlist.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Not authorized to update this playlist");
        }

        playlist.setTitle(request.getTitle());
        playlist.setDescription(request.getDescription());
        playlist.setCoverUrl(request.getCoverUrl());
        if (request.getIsPublic() != null) {
            playlist.setIsPublic(request.getIsPublic());
        }

        playlistRepository.save(playlist);
        return toDto(playlist);
    }

    @Transactional
    public void deletePlaylist(Long id, String username) {
        Playlist playlist = playlistRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Playlist not found"));

        if (!playlist.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Not authorized to delete this playlist");
        }

        playlistRepository.delete(playlist);
    }

    @Transactional
    public void addSongToPlaylist(Long playlistId, Long songId, String username) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new RuntimeException("Playlist not found"));

        if (!playlist.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Not authorized to modify this playlist");
        }

        if (playlistSongRepository.existsByPlaylistIdAndSongId(playlistId, songId)) {
            throw new RuntimeException("Song already in playlist");
        }

        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new RuntimeException("Song not found"));

        Integer maxOrder = playlistSongRepository.findMaxSortOrderByPlaylistId(playlistId);
        int nextOrder = (maxOrder != null) ? maxOrder + 1 : 0;

        PlaylistSong playlistSong = PlaylistSong.builder()
                .playlist(playlist)
                .song(song)
                .sortOrder(nextOrder)
                .build();

        playlistSongRepository.save(playlistSong);
    }

    @Transactional
    public void removeSongFromPlaylist(Long playlistId, Long songId, String username) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new RuntimeException("Playlist not found"));

        if (!playlist.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Not authorized to modify this playlist");
        }

        playlistSongRepository.deleteByPlaylistIdAndSongId(playlistId, songId);
    }

    private PlaylistDto toDto(Playlist playlist) {
        List<SongDto> songs = playlist.getPlaylistSongs().stream()
                .map(ps -> songService.getSong(ps.getSong().getId()))
                .toList();

        return PlaylistDto.builder()
                .id(playlist.getId())
                .title(playlist.getTitle())
                .description(playlist.getDescription())
                .coverUrl(playlist.getCoverUrl())
                .isPublic(playlist.getIsPublic())
                .songCount(playlist.getPlaylistSongs().size())
                .createdAt(playlist.getCreatedAt())
                .updatedAt(playlist.getUpdatedAt())
                .songs(songs)
                .build();
    }

    private PageResponse<PlaylistDto> toPageResponse(Page<Playlist> page) {
        return PageResponse.<PlaylistDto>builder()
                .content(page.getContent().stream().map(this::toDto).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }
}
