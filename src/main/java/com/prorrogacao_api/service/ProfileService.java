package com.prorrogacao_api.service;

import com.prorrogacao_api.dto.PhotoUploadUrlRequest;
import com.prorrogacao_api.dto.PhotoUploadUrlResponse;
import com.prorrogacao_api.dto.ProfileRequest;
import com.prorrogacao_api.dto.ProfileResponse;
import com.prorrogacao_api.exception.InvalidFileException;
import com.prorrogacao_api.exception.ProfileNotFoundException;
import com.prorrogacao_api.exception.UserNotFoundException;
import com.prorrogacao_api.model.Profile;
import com.prorrogacao_api.model.User;
import com.prorrogacao_api.repository.ProfileRepository;
import com.prorrogacao_api.repository.UserRepository;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ProfileService {

    private static final long MAX_PHOTO_SIZE_BYTES = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_PHOTO_CONTENT_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
    private static final String PHOTO_FOLDER = "profiles";

    private final ProfileRepository profileRepository;
    private final UserRepository userRepository;
    private final StorageService storageService;

    @Transactional(readOnly = true)
    public ProfileResponse getMyProfile(Long userId) {
        return toResponse(findByUserIdOrThrow(userId));
    }

    public ProfileResponse saveProfile(Long userId, ProfileRequest request) {
        Profile profile = profileRepository.findByUserId(userId).orElseGet(() -> newProfileFor(userId));

        String previousPhotoUrl = profile.getPhotoUrl();

        profile.setNickname(request.nickname());
        profile.setPosition(request.position());
        profile.setSecondaryPosition(request.secondaryPosition());
        profile.setDominantFoot(request.dominantFoot());
        profile.setPhotoUrl(request.photoUrl());
        profile.setBirthDate(request.birthDate());
        profile.setPreferredJerseyNumber(request.preferredJerseyNumber());
        profile.setAttackRating(request.attackRating());
        profile.setDefenseRating(request.defenseRating());
        profile.setPhysicalRating(request.physicalRating());
        profile.setSkillRating(request.skillRating());

        Profile saved = profileRepository.save(profile);

        if (previousPhotoUrl != null && !previousPhotoUrl.equals(saved.getPhotoUrl())) {
            storageService.deleteObject(storageService.extractKeyFromPublicUrl(previousPhotoUrl));
        }

        return toResponse(saved);
    }

    public PhotoUploadUrlResponse requestPhotoUploadUrl(Long userId, PhotoUploadUrlRequest request) {
        if (!ALLOWED_PHOTO_CONTENT_TYPES.contains(request.contentType())) {
            throw new InvalidFileException("Tipo de arquivo não suportado. Envie uma imagem JPEG, PNG ou WEBP.");
        }
        if (request.fileSize() > MAX_PHOTO_SIZE_BYTES) {
            throw new InvalidFileException("Arquivo muito grande. O limite é de 5MB.");
        }

        String key = storageService.buildObjectKey(PHOTO_FOLDER, "user-" + userId, request.fileName());
        String uploadUrl = storageService.generatePresignedUploadUrl(key, request.contentType());
        String photoUrl = storageService.getPublicUrl(key);

        return new PhotoUploadUrlResponse(uploadUrl, photoUrl);
    }

    private Profile newProfileFor(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado."));
        return Profile.builder().user(user).build();
    }

    private Profile findByUserIdOrThrow(Long userId) {
        return profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ProfileNotFoundException("Perfil não encontrado."));
    }

    private ProfileResponse toResponse(Profile profile) {
        return new ProfileResponse(
                profile.getNickname(),
                profile.getPosition(),
                profile.getSecondaryPosition(),
                profile.getDominantFoot(),
                profile.getPhotoUrl(),
                profile.getBirthDate(),
                profile.getPreferredJerseyNumber(),
                profile.getAttackRating(),
                profile.getDefenseRating(),
                profile.getPhysicalRating(),
                profile.getSkillRating()
        );
    }
}
