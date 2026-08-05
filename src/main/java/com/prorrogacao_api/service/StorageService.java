package com.prorrogacao_api.service;

import java.time.Duration;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

@Service
@RequiredArgsConstructor
public class StorageService {

    private static final Logger log = LoggerFactory.getLogger(StorageService.class);
    private static final Duration UPLOAD_URL_VALIDITY = Duration.ofMinutes(10);

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;

    @Value("${aws.s3.bucket}")
    private String bucket;

    @Value("${aws.cloudfront-domain}")
    private String cloudFrontDomain;

    public String buildObjectKey(String folder, String ownerId, String fileName) {
        return "%s/%s/%s-%s".formatted(folder, ownerId, UUID.randomUUID(), sanitizeFileName(fileName));
    }

    public String generatePresignedUploadUrl(String key, String contentType) {
        PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType(contentType)
                .build();

        PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                .signatureDuration(UPLOAD_URL_VALIDITY)
                .putObjectRequest(putRequest)
                .build();

        return s3Presigner.presignPutObject(presignRequest).url().toString();
    }

    public String getPublicUrl(String key) {
        return "%s/%s".formatted(cloudFrontDomain, key);
    }

    public String extractKeyFromPublicUrl(String url) {
        String prefix = cloudFrontDomain + "/";
        if (url == null || !url.startsWith(prefix)) {
            return null;
        }
        return url.substring(prefix.length());
    }

    public void deleteObject(String key) {
        if (key == null) {
            return;
        }
        try {
            s3Client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(key).build());
        } catch (SdkException e) {
            log.warn("Falha ao remover objeto {} do S3: {}", key, e.getMessage());
        }
    }

    private String sanitizeFileName(String fileName) {
        if (fileName == null) {
            return "file";
        }
        String baseName = fileName.replace('\\', '/');
        baseName = baseName.substring(baseName.lastIndexOf('/') + 1);
        String sanitized = baseName.replaceAll("[^a-zA-Z0-9._-]", "_");
        if (sanitized.isBlank() || sanitized.chars().allMatch(c -> c == '.')) {
            return "file";
        }
        return sanitized;
    }
}
