package com.hankki.app.common;

import com.hankki.app.common.mapper.UploadedImageMapper;
import com.hankki.app.member.service.ProfileImageStorageService;
import com.hankki.app.review.service.ReviewPhotoStorageService;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.zip.CRC32;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.mock.web.MockMultipartFile;
import static org.junit.jupiter.api.Assertions.*;

class ImageFileStorageTest {
    private static final String OLD_FILE = "0123456789abcdef0123456789abcdef.png";
    @TempDir Path directory;
    private final MemoryUploadedImageMapper memory = new MemoryUploadedImageMapper();

    private AnnotationConfigApplicationContext storageContext(Map<String,Object> settings) {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
        context.getEnvironment().getPropertySources().remove("systemProperties");
        context.getEnvironment().getPropertySources().remove("systemEnvironment");
        java.util.Map<String,Object> local = new java.util.HashMap<>();
        local.put("user.home", directory.toString()); local.putAll(settings);
        context.getEnvironment().getPropertySources().addFirst(new MapPropertySource("uploadTest", local));
        context.registerBean(UploadedImageMapper.class, () -> memory);
        context.register(ProfileImageStorageService.class, ReviewPhotoStorageService.class);
        context.refresh();
        return context;
    }

    @Test void photosAreSavedInTheDatabaseAndNotAsFiles() throws Exception {
        try (AnnotationConfigApplicationContext context = storageContext(Map.of("HANKKI_UPLOAD_DIR", directory.toString()))) {
            String profile = context.getBean(ProfileImageStorageService.class).store(png());
            String review = context.getBean(ReviewPhotoStorageService.class).store(png());
            assertTrue(profile.startsWith("/uploads/profiles/"));
            assertTrue(review.startsWith("/uploads/reviews/"));
            assertEquals("image/png", memory.rows.get(profile).getContentType());
            assertEquals(memory.rows.get(review).getImageData().length, memory.rows.get(review).getFileSize());
            assertEquals(0, fileCount());
        }
    }

    @Test void perTypeSettingStillFindsOlderFiles() throws Exception {
        Path custom = Files.createDirectories(directory.resolve("custom"));
        Files.write(custom.resolve(OLD_FILE), png().getBytes());
        try (AnnotationConfigApplicationContext context = storageContext(Map.of(
                "HANKKI_UPLOAD_DIR", directory.resolve("root").toString(),
                "hankki.profile-upload-dir", custom.toString()))) {
            assertNotNull(context.getBean(ProfileImageStorageService.class).load(OLD_FILE));
        }
    }

    @Test void missingRootStillFindsOlderFilesInUserHome() throws Exception {
        Path reviews = Files.createDirectories(directory.resolve("hankki-uploads/reviews"));
        Files.write(reviews.resolve(OLD_FILE), png().getBytes());
        try (AnnotationConfigApplicationContext context = storageContext(Map.of("user.home", directory.toString()))) {
            assertNotNull(context.getBean(ReviewPhotoStorageService.class).load(OLD_FILE));
            assertNull(context.getBean(ProfileImageStorageService.class).load(OLD_FILE));
        }
    }

    @Test void oversizedHeaderIsRejectedBeforeMissingPixelDataIsDecoded() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        out.writeLong(0x89504E470D0A1A0AL);
        byte[] header = ByteBuffer.allocate(13).putInt(6001).putInt(1)
                .put((byte)8).put((byte)2).put((byte)0).put((byte)0).put((byte)0).array();
        chunk(out, "IHDR", header);
        chunk(out, "IEND", new byte[0]);
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () ->
                new ReviewPhotoStorageService(memory, directory.toString()).store(
                    new MockMultipartFile("photo", "large.png", "image/png", bytes.toByteArray())));
        assertTrue(error.getMessage().contains("5000"));
        assertTrue(memory.rows.isEmpty());
    }

    @Test void disguisedGifAndOversizedUploadAreRejected() throws Exception {
        ByteArrayOutputStream gif = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(1,1,BufferedImage.TYPE_INT_RGB), "gif", gif);
        ReviewPhotoStorageService storage = new ReviewPhotoStorageService(memory, directory.toString());
        assertThrows(IllegalArgumentException.class, () -> storage.store(
                new MockMultipartFile("photo", "fake.png", "image/png", gif.toByteArray())));
        assertThrows(IllegalArgumentException.class, () -> storage.store(
                new MockMultipartFile("photo", "big.png", "image/png", new byte[2*1024*1024+1])));
        assertNull(storage.load("../outside.png"));
        assertTrue(memory.rows.isEmpty());
    }

    private long fileCount() throws Exception {
        try (java.util.stream.Stream<Path> files = Files.list(directory)) { return files.count(); }
    }
    private MockMultipartFile png() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(2,2,BufferedImage.TYPE_INT_RGB), "png", bytes);
        return new MockMultipartFile("photo","photo.png","image/png",bytes.toByteArray());
    }
    private void chunk(DataOutputStream out, String type, byte[] body) throws Exception {
        byte[] tag = type.getBytes(StandardCharsets.US_ASCII);
        out.writeInt(body.length); out.write(tag); out.write(body);
        CRC32 crc = new CRC32(); crc.update(tag); crc.update(body); out.writeInt((int)crc.getValue());
    }
}
