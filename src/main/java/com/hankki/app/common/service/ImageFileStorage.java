package com.hankki.app.common.service;

import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.Collections;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.dao.DataAccessException;
import org.springframework.web.multipart.MultipartFile;

import com.drew.imaging.jpeg.JpegMetadataReader;
import com.drew.imaging.jpeg.JpegProcessingException;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifIFD0Directory;
import com.drew.metadata.exif.ExifReader;
import com.hankki.app.common.mapper.UploadedImageMapper;
import com.hankki.app.common.model.UploadedImageDto;

public abstract class ImageFileStorage {	// 사진을 검사해서 공유 DB에 저장하는 공통 처리. 프로필 사진과 리뷰 사진이 함께 쓴다
    private static final Logger log = LoggerFactory.getLogger(ImageFileStorage.class);
    private static final long MAX_BYTES = 2 * 1024 * 1024;
    private final UploadedImageMapper imageMapper;
    private final Path uploadDirectory;	// DB로 옮기기 전에 이 PC에 저장한 사진을 읽는 폴더
    private final String urlPrefix;		// 화면에서 사진을 부르는 주소의 앞부분
    private final String label;			// 안내 문구에 넣는 사진 이름

    protected ImageFileStorage(UploadedImageMapper imageMapper, String directory, String urlPrefix, String label) {
        this.imageMapper = imageMapper;
        this.uploadDirectory = Paths.get(directory).toAbsolutePath().normalize();
        this.urlPrefix = urlPrefix;
        this.label = label;
    }

    public String store(MultipartFile image) {
        if (image == null || image.isEmpty()) return null;
        if (image.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException(label + "은 2MB 이하로 선택해 주세요.");
        }

        String extension;
        if ("image/jpeg".equalsIgnoreCase(image.getContentType())) {
            extension = ".jpg";
        } else if ("image/png".equalsIgnoreCase(image.getContentType())) {
            extension = ".png";
        } else {
            throw new IllegalArgumentException(label + "은 JPG 또는 PNG 파일만 등록할 수 있습니다.");
        }

        String path = urlPrefix + UUID.randomUUID().toString().replace("-", "") + extension;

        try {
            BufferedImage decoded = readImage(image);
            ByteArrayOutputStream encoded = new ByteArrayOutputStream();
            if (!ImageIO.write(decoded, extension.substring(1), encoded)) {
                throw new IllegalArgumentException(label + " 형식을 변환하지 못했습니다.");
            }
            decoded.flush();

            UploadedImageDto row = new UploadedImageDto();
            row.setFilePath(path);
            row.setContentType(".png".equals(extension) ? "image/png" : "image/jpeg");
            row.setFileSize((long) encoded.size());
            row.setImageData(encoded.toByteArray());
            imageMapper.insertImage(row);	// 트랜잭션 안에서 부르면 실패할 때 사진도 함께 되돌려진다
            return path;
        } catch (IOException | DataAccessException ex) {
            throw new IllegalStateException(label + "을 저장하지 못했습니다.", ex);
        }
    }


    private BufferedImage readImage(MultipartFile image) throws IOException {
        try (InputStream input = image.getInputStream();
                ImageInputStream stream = ImageIO.createImageInputStream(input)) {
            if (stream == null) throw new IllegalArgumentException("정상적인 이미지 파일을 선택해 주세요.");
            Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
            if (!readers.hasNext()) throw new IllegalArgumentException("정상적인 이미지 파일을 선택해 주세요.");
            ImageReader reader = readers.next();
            try {
                reader.setInput(stream, true, true);
                String format = reader.getFormatName();
                if (!"JPEG".equalsIgnoreCase(format) && !"PNG".equalsIgnoreCase(format)) {
                    throw new IllegalArgumentException(label + "은 JPG 또는 PNG 파일만 등록할 수 있습니다.");
                }
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width < 1 || height < 1 || width > 5000 || height > 5000) {
                    throw new IllegalArgumentException("가로와 세로 5000px 이하의 사진을 선택해 주세요.");
                }
                int orientation = "JPEG".equalsIgnoreCase(format) ? readOrientation(image) : 1;
                return orientImage(reader.read(0), orientation);
            } finally {
                reader.dispose();
            }
        }
    }

    private int readOrientation(MultipartFile image) throws IOException {
        try (InputStream input = image.getInputStream()) {
            Metadata metadata = JpegMetadataReader.readMetadata(input, Collections.singletonList(new ExifReader()));
            ExifIFD0Directory directory = metadata.getFirstDirectoryOfType(ExifIFD0Directory.class);
            Integer orientation = directory == null ? null : directory.getInteger(ExifIFD0Directory.TAG_ORIENTATION);
            return orientation != null && orientation >= 1 && orientation <= 8 ? orientation : 1;
        } catch (JpegProcessingException invalidMetadata) {
            return 1; // 촬영 방향을 읽지 못하면 원래 방향을 유지한다.
        }
    }

    private BufferedImage orientImage(BufferedImage image, int orientation) {
        int width = image.getWidth();
        int height = image.getHeight();
        AffineTransform transform = new AffineTransform();
        switch (orientation) {
            case 2: transform.setTransform(-1, 0, 0, 1, width, 0); break; // 좌우 반전
            case 3: transform.setTransform(-1, 0, 0, -1, width, height); break; // 180도
            case 4: transform.setTransform(1, 0, 0, -1, 0, height); break; // 상하 반전
            case 5: transform.setTransform(0, 1, 1, 0, 0, 0); break; // 대각선 반전
            case 6: transform.setTransform(0, 1, -1, 0, height, 0); break; // 시계 방향 90도
            case 7: transform.setTransform(0, -1, -1, 0, height, width); break; // 반대 대각선 반전
            case 8: transform.setTransform(0, -1, 1, 0, 0, width); break; // 반시계 방향 90도
            default: return image;
        }
        BufferedImage oriented = new BufferedImage(orientation >= 5 ? height : width,
                orientation >= 5 ? width : height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = oriented.createGraphics();
        try {
            graphics.drawImage(image, transform, null);
        } finally {
            graphics.dispose();
            image.flush();
        }
        return oriented;
    }

    public Resource load(String fileName) {
        if (!fileName.matches("[0-9a-f]{32}\\.(jpg|png)")) return null;	// 저장할 때 만든 이름만 읽는다
        try {
            UploadedImageDto row = imageMapper.findImage(urlPrefix + fileName);
            if (row != null) return new ByteArrayResource(row.getImageData());
        } catch (DataAccessException ex) {
            log.warn("{}을 DB에서 읽지 못해 이 PC의 파일을 찾습니다.", label, ex);
        }
        Path file = uploadDirectory.resolve(fileName).normalize();	// DB로 옮기기 전에 이 PC에 저장한 사진
        return Files.isRegularFile(file) ? new FileSystemResource(file) : null;
    }

    public void delete(String path) {
        if (path == null || !path.startsWith(urlPrefix)) return;
        String fileName = path.substring(urlPrefix.length());
        if (!fileName.matches("[0-9a-f]{32}\\.(jpg|png)")) return;
        try {
            imageMapper.deleteImage(path);
            Files.deleteIfExists(uploadDirectory.resolve(fileName).normalize());	// DB로 옮기기 전의 파일이면 함께 지운다
        } catch (IOException | DataAccessException ex) {
            // DB 저장 오류가 사진 정리 오류로 가려지지 않게 합니다.
            log.warn("{}을 지우지 못했습니다.", label, ex);
        }
    }
}
