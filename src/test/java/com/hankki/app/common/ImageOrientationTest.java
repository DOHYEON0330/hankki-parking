package com.hankki.app.common;

import com.hankki.app.common.service.ImageFileStorage;
import com.hankki.app.member.service.ProfileImageStorageService;
import com.hankki.app.review.service.ReviewPhotoStorageService;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockMultipartFile;
import static org.junit.jupiter.api.Assertions.*;

class ImageOrientationTest {
    private static final int WIDTH = 48, HEIGHT = 32;
    private static final Color[] COLORS = {Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW};
    @TempDir Path directory;

    @ParameterizedTest
    @CsvSource({"1,0123", "2,1032", "3,3210", "4,2301", "5,0213", "6,2031", "7,3120", "8,1302"})
    void storesJpegInDisplayOrientationForProfilesAndReviews(int orientation, String corners) throws Exception {
        for (ByteOrder order : new ByteOrder[] {ByteOrder.LITTLE_ENDIAN, ByteOrder.BIG_ENDIAN}) {
            assertStored(withExif(jpeg(), exif(orientation, order)), orientation >= 5, corners);
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 9})
    void invalidOrientationKeepsOriginalPixels(int orientation) throws Exception {
        assertStored(withExif(jpeg(), exif(orientation, ByteOrder.LITTLE_ENDIAN)), false, "0123");
    }

    @Test void jpegWithoutExifKeepsOriginalPixels() throws Exception {
        assertStored(jpeg(), false, "0123");
    }

    @Test void brokenExifDoesNotRejectOtherwiseValidJpeg() throws Exception {
        assertStored(withExif(jpeg(), new byte[] {'E','x','i','f',0,0,'I','I',42,0}), false, "0123");
    }

    @Test void pngKeepsDimensionsAndTransparency() throws Exception {
        BufferedImage source = new BufferedImage(3, 2, BufferedImage.TYPE_INT_ARGB);
        source.setRGB(1, 1, 0x804080c0);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(source, "png", bytes);
        for (ImageFileStorage storage : storages()) {
            String path = storage.store(new MockMultipartFile("photo", "alpha.png", "image/png", bytes.toByteArray()));
            BufferedImage saved = read(storage.load(fileName(path)));
            try {
                assertEquals(3, saved.getWidth());
                assertEquals(2, saved.getHeight());
                assertEquals(0, saved.getRGB(0, 0));
                assertEquals(source.getRGB(1, 1), saved.getRGB(1, 1));
            } finally { saved.flush(); }
        }
        source.flush();
    }

    private void assertStored(byte[] jpeg, boolean swapped, String corners) throws Exception {
        for (ImageFileStorage storage : storages()) {
            String path = storage.store(new MockMultipartFile("photo", "phone.jpg", "image/jpeg", jpeg));
            assertImage(storage.load(fileName(path)), swapped, corners);
            // 다시 올려도 촬영 방향이 두 번 적용되면 안 된다.
            byte[] normalized = bytes(storage.load(fileName(path)));
            String again = storage.store(new MockMultipartFile("photo", "saved.jpg", "image/jpeg", normalized));
            assertImage(storage.load(fileName(again)), swapped, corners);
        }
    }

    private byte[] bytes(org.springframework.core.io.Resource resource) throws Exception {
        try (java.io.InputStream in = resource.getInputStream()) { return in.readAllBytes(); }
    }

    private BufferedImage read(org.springframework.core.io.Resource resource) throws Exception {
        return ImageIO.read(new java.io.ByteArrayInputStream(bytes(resource)));
    }

    private void assertImage(org.springframework.core.io.Resource file, boolean swapped, String corners) throws Exception {
        BufferedImage saved = read(file);
        assertNotNull(saved);
        try {
            assertEquals(swapped ? HEIGHT : WIDTH, saved.getWidth());
            assertEquals(swapped ? WIDTH : HEIGHT, saved.getHeight());
            for (int corner = 0; corner < 4; corner++) {
                int x = saved.getWidth() * (corner % 2 == 0 ? 1 : 3) / 4;
                int y = saved.getHeight() * (corner < 2 ? 1 : 3) / 4;
                Color actual = new Color(saved.getRGB(x, y));
                Color expected = COLORS[corners.charAt(corner) - '0'];
                assertTrue(Math.abs(actual.getRed() - expected.getRed()) <= 35
                        && Math.abs(actual.getGreen() - expected.getGreen()) <= 35
                        && Math.abs(actual.getBlue() - expected.getBlue()) <= 35,
                        "Wrong color at corner " + corner + ": " + actual + ", expected " + expected);
            }
        } finally { saved.flush(); }
    }

    private ImageFileStorage[] storages() {
        MemoryUploadedImageMapper memory = new MemoryUploadedImageMapper();
        return new ImageFileStorage[] {
            new ProfileImageStorageService(memory, directory.resolve("profiles").toString()),
            new ReviewPhotoStorageService(memory, directory.resolve("reviews").toString())
        };
    }

    private byte[] jpeg() throws Exception {
        BufferedImage source = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                int corner = (y < HEIGHT / 2 ? 0 : 2) + (x < WIDTH / 2 ? 0 : 1);
                source.setRGB(x, y, COLORS[corner].getRGB());
            }
        }
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        ImageIO.write(source, "jpg", bytes);
        source.flush();
        return bytes.toByteArray();
    }

    private byte[] exif(int orientation, ByteOrder order) {
        ByteBuffer bytes = ByteBuffer.allocate(32).order(order);
        bytes.put(new byte[] {'E','x','i','f',0,0});
        bytes.putShort((short)(order == ByteOrder.LITTLE_ENDIAN ? 0x4949 : 0x4d4d));
        bytes.putShort((short)42).putInt(8); // TIFF header and first IFD offset.
        bytes.putShort((short)1);
        bytes.putShort((short)0x0112).putShort((short)3).putInt(1);
        bytes.putShort((short)orientation).putShort((short)0).putInt(0);
        return bytes.array();
    }

    private byte[] withExif(byte[] jpeg, byte[] exif) throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(bytes);
        out.write(jpeg, 0, 2); // JPEG SOI.
        out.writeShort(0xffe1); out.writeShort(exif.length + 2); out.write(exif);
        out.write(jpeg, 2, jpeg.length - 2);
        return bytes.toByteArray();
    }

    private String fileName(String path) { return path.substring(path.lastIndexOf('/') + 1); }
}
