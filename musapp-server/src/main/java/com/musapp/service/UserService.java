package com.musapp.service;

import com.musapp.dto.*;
import com.musapp.entity.PlayHistory;
import com.musapp.entity.Song;
import com.musapp.entity.User;
import com.musapp.entity.UserFavorite;
import com.musapp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserFavoriteRepository userFavoriteRepository;
    private final PlayHistoryRepository playHistoryRepository;
    private final SongRepository songRepository;
    private final SongService songService;

    public AuthResponse.UserDto getProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return AuthResponse.UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .avatarUrl(user.getAvatarUrl())
                .role(user.getRole().name())
                .build();
    }

    @Transactional
    public AuthResponse.UserDto updateProfile(String username, String nickname, String avatarUrl) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (nickname != null) user.setNickname(nickname);
        if (avatarUrl != null) user.setAvatarUrl(avatarUrl);
        userRepository.save(user);
        return AuthResponse.UserDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .nickname(user.getNickname())
                .avatarUrl(user.getAvatarUrl())
                .role(user.getRole().name())
                .build();
    }

    @Transactional
    public boolean toggleFavorite(String username, Long songId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new RuntimeException("Song not found"));

        var existing = userFavoriteRepository.findByUserIdAndSongId(user.getId(), songId);
        if (existing.isPresent()) {
            userFavoriteRepository.delete(existing.get());
            return false;
        } else {
            UserFavorite favorite = UserFavorite.builder()
                    .user(user)
                    .song(song)
                    .build();
            userFavoriteRepository.save(favorite);
            return true;
        }
    }

    public boolean isFavorite(String username, Long songId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return userFavoriteRepository.existsByUserIdAndSongId(user.getId(), songId);
    }

    public PageResponse<SongDto> getFavorites(String username, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Page<UserFavorite> page = userFavoriteRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable);
        return PageResponse.<SongDto>builder()
                .content(page.getContent().stream()
                        .map(f -> songService.getSong(f.getSong().getId()))
                        .toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    @Transactional
    public void recordPlayHistory(String username, Long songId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new RuntimeException("Song not found"));

        PlayHistory history = PlayHistory.builder()
                .user(user)
                .song(song)
                .build();
        playHistoryRepository.save(history);
        songService.incrementPlayCount(songId);
    }

    public PageResponse<SongDto> getPlayHistory(String username, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Page<PlayHistory> page = playHistoryRepository.findByUserIdOrderByPlayedAtDesc(user.getId(), pageable);
        return PageResponse.<SongDto>builder()
                .content(page.getContent().stream()
                        .map(h -> songService.getSong(h.getSong().getId()))
                        .toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }
}
