package com.hankki.app.member.service;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import javax.imageio.ImageIO;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProfileImageStorageService {
    private static final long MAX_BYTES = 2 * 1024 * 1024;
    private final Path uploadDirectory;

    public ProfileImageStorageService(
            @Value("${hankki.profile-upload-dir:${user.home}/hankki-uploads/profiles}") String directory) {
        this.uploadDirectory = Paths.get(directory).toAbsolutePath().normalize();
    }

    public String store(MultipartFile image) {
        if (image == null || image.isEmpty()) return null;
        if (image.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("프로필 사진은 2MB 이하로 선택해 주세요.");
        }

        String extension;
        if ("image/jpeg".equalsIgnoreCase(image.getContentType())) {
            extension = ".jpg";
        } else if ("image/png".equalsIgnoreCase(image.getContentType())) {
            extension = ".png";
        } else {
            throw new IllegalArgumentException("프로필 사진은 JPG 또는 PNG 파일만 등록할 수 있습니다.");
        }

        String fileName = UUID.randomUUID().toString().replace("-", "") + extension;
        Path destination = uploadDirectory.resolve(fileName).normalize();
        if (!destination.getParent().equals(uploadDirectory)) {
            throw new IllegalArgumentException("프로필 사진 경로가 올바르지 않습니다.");
        }

        try {
            BufferedImage decoded;
            try (InputStream input = image.getInputStream()) {
                decoded = ImageIO.read(input);
            }
            if (decoded == null) {
                throw new IllegalArgumentException("정상적인 이미지 파일을 선택해 주세요.");
            }
            if (decoded.getWidth() > 5000 || decoded.getHeight() > 5000) {
                throw new IllegalArgumentException("가로·세로 5000px 이하의 사진을 선택해 주세요.");
            }
            Files.createDirectories(uploadDirectory);
            if (!ImageIO.write(decoded, extension.substring(1), destination.toFile())) {
                Files.deleteIfExists(destination);    // 변환하지 못하면 빈 파일이 남지 않게 지운다
                throw new IllegalArgumentException("프로필 사진 형식을 변환하지 못했습니다.");
            }
            decoded.flush();
            return "/uploads/profiles/" + fileName;
        } catch (IOException ex) {
            try { Files.deleteIfExists(destination); } catch (IOException ignored) { }
            throw new IllegalStateException("프로필 사진을 저장하지 못했습니다.", ex);
        }
    }

    public Resource load(String fileName) {
        if (!fileName.matches("[0-9a-f]{32}\\.(jpg|png)")) return null;    // 저장할 때 만든 이름만 읽는다
        Path file = uploadDirectory.resolve(fileName).normalize();
        return Files.isRegularFile(file) ? new FileSystemResource(file) : null;
    }

    public void delete(String profilePath) {
        if (profilePath == null || !profilePath.startsWith("/uploads/profiles/")) return;
        Path file = uploadDirectory.resolve(profilePath.substring("/uploads/profiles/".length())).normalize();
        if (!file.getParent().equals(uploadDirectory)) return;
        try {
            Files.deleteIfExists(file);
        } catch (IOException ignored) {
            // 회원 DB 저장 오류가 업로드 파일 정리 오류로 가려지지 않게 합니다.
        }
    }
}
