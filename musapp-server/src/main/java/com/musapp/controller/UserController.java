package com.musapp.controller;

import com.musapp.dto.*;
import com.musapp.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<AuthResponse.UserDto>> getProfile(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(userService.getProfile(authentication.getName())));
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<AuthResponse.UserDto>> updateProfile(
            Authentication authentication,
            @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Profile updated",
                userService.updateProfile(authentication.getName(), request.getNickname(), request.getAvatarUrl())));
    }

    @GetMapping("/favorites")
    public ResponseEntity<ApiResponse<PageResponse<SongDto>>> getFavorites(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ApiResponse.success(
                userService.getFavorites(authentication.getName(), pageable)));
    }

    @PostMapping("/favorites/{songId}")
    public ResponseEntity<ApiResponse<Boolean>> toggleFavorite(
            Authentication authentication,
            @PathVariable Long songId) {
        boolean added = userService.toggleFavorite(authentication.getName(), songId);
        return ResponseEntity.ok(ApiResponse.success(added ? "Added to favorites" : "Removed from favorites", added));
    }

    @GetMapping("/favorites/{songId}/check")
    public ResponseEntity<ApiResponse<Boolean>> checkFavorite(
            Authentication authentication,
            @PathVariable Long songId) {
        return ResponseEntity.ok(ApiResponse.success(
                userService.isFavorite(authentication.getName(), songId)));
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<PageResponse<SongDto>>> getPlayHistory(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ApiResponse.success(
                userService.getPlayHistory(authentication.getName(), pageable)));
    }

    @PostMapping("/history/{songId}")
    public ResponseEntity<ApiResponse<Void>> recordPlayHistory(
            Authentication authentication,
            @PathVariable Long songId) {
        userService.recordPlayHistory(authentication.getName(), songId);
        return ResponseEntity.ok(ApiResponse.success("Play recorded", null));
    }

    @lombok.Data
    public static class UpdateProfileRequest {
        private String nickname;
        private String avatarUrl;
    }
}
