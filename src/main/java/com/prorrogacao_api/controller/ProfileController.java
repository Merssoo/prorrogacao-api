package com.prorrogacao_api.controller;

import com.prorrogacao_api.dto.PhotoUploadUrlRequest;
import com.prorrogacao_api.dto.PhotoUploadUrlResponse;
import com.prorrogacao_api.dto.ProfileRequest;
import com.prorrogacao_api.dto.ProfileResponse;
import com.prorrogacao_api.security.AuthenticatedUser;
import com.prorrogacao_api.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    public ProfileResponse getMyProfile(@AuthenticationPrincipal AuthenticatedUser authenticatedUser) {
        return profileService.getMyProfile(authenticatedUser.id());
    }

    @PutMapping
    public ProfileResponse saveProfile(@AuthenticationPrincipal AuthenticatedUser authenticatedUser,
                                        @Valid @RequestBody ProfileRequest request) {
        return profileService.saveProfile(authenticatedUser.id(), request);
    }

    @PostMapping("/photo-upload-url")
    public PhotoUploadUrlResponse requestPhotoUploadUrl(@AuthenticationPrincipal AuthenticatedUser authenticatedUser,
                                                          @Valid @RequestBody PhotoUploadUrlRequest request) {
        return profileService.requestPhotoUploadUrl(authenticatedUser.id(), request);
    }
}
