package com.hankki.app.admin;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.hankki.app.common.mapper.UploadedImageMapper;
import com.hankki.app.member.controller.ProfileImageController;
import com.hankki.app.member.service.ProfileImageStorageService;
import com.hankki.app.review.service.ReviewPhotoStorageService;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.Resource;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/** 서버가 다른 PC에 있어도 공유 DB의 같은 사진을 보는지 실제 SQL로 H2에서 확인한다. */
class UploadedImageDatabaseTest {
    private static final String OLD_FILE = "0123456789abcdef0123456789abcdef.png";
    @TempDir Path serverA;
    @TempDir Path serverB;
    AdminDatabaseIntegrationTest fixture;
    UploadedImageMapper mapper;

    @BeforeEach void setup() {
        fixture = new AdminDatabaseIntegrationTest();
        fixture.setup();
        mapper = fixture.context.getBean(UploadedImageMapper.class);
    }
    @AfterEach void close() { fixture.close(); }

    private ProfileImageStorageService profile(Path directory) { return new ProfileImageStorageService(mapper, directory.toString()); }
    private String name(String path) { return path.substring(path.lastIndexOf('/') + 1); }
    private byte[] bytes(Resource resource) throws Exception { try (var in = resource.getInputStream()) { return in.readAllBytes(); } }
    private int rows() { return fixture.jdbc.queryForObject("SELECT COUNT(*) FROM tblUploadedImage", Integer.class); }
    private long files(Path directory) throws Exception { try (Stream<Path> list = Files.list(directory)) { return list.count(); } }

    private MockMultipartFile noisyPng() throws Exception {	// 압축되지 않아 큰 BLOB이 되는 사진
        BufferedImage image = new BufferedImage(300, 300, BufferedImage.TYPE_INT_RGB);
        Random random = new Random(7);
        for (int y = 0; y < 300; y++) for (int x = 0; x < 300; x++) image.setRGB(x, y, random.nextInt(0xFFFFFF));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        assertTrue(out.size() > 100_000, "큰 사진으로 시험한다");
        return new MockMultipartFile("photo", "photo.png", "image/png", out.toByteArray());
    }

    @Test void photoUploadedThroughOneServerOpensOnAnother() throws Exception {
        String path = profile(serverA).store(noisyPng());
        Resource read = profile(serverB).load(name(path));
        assertNotNull(read);
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes(read)));
        assertEquals(300, image.getWidth());
        assertEquals(0, files(serverA));
        assertEquals(1, rows());
    }

    @Test void profileAndReviewAddressesAreSeparate() throws Exception {
        String path = profile(serverA).store(noisyPng());
        assertNull(new ReviewPhotoStorageService(mapper, serverB.toString()).load(name(path)));
    }

    @Test void deleteRemovesTheSavedPhoto() throws Exception {
        ProfileImageStorageService storage = profile(serverA);
        String path = storage.store(noisyPng());
        storage.delete(path);
        assertEquals(0, rows());
        assertNull(storage.load(name(path)));
    }

    @Test void olderFileOnThisPcStillOpensAndCanBeDeleted() throws Exception {
        Files.write(serverA.resolve(OLD_FILE), noisyPng().getBytes());
        ProfileImageStorageService storage = profile(serverA);
        assertNotNull(storage.load(OLD_FILE));
        assertNull(profile(serverB).load(OLD_FILE), "다른 PC에는 옛 파일이 없다");
        storage.delete("/uploads/profiles/" + OLD_FILE);
        assertEquals(0, files(serverA));
    }

    @Test void missingTableKeepsOlderFilesAndReportsSaveFailure() throws Exception {
        Files.write(serverA.resolve(OLD_FILE), noisyPng().getBytes());
        fixture.jdbc.execute("DROP TABLE tblUploadedImage");
        ProfileImageStorageService storage = profile(serverA);
        assertNotNull(storage.load(OLD_FILE));
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> storage.store(noisyPng()));
        assertTrue(error.getMessage().contains("저장하지 못했습니다"));
    }

    @Test void controllerServesDatabasePhotoWithPrivateCache() throws Exception {
        ProfileImageStorageService storage = profile(serverA);
        String path = storage.store(noisyPng());
        MockHttpServletResponse response = MockMvcBuilders.standaloneSetup(new ProfileImageController(storage)).build()
            .perform(get(path)).andReturn().getResponse();
        assertEquals(200, response.getStatus());
        assertEquals("image/png", response.getContentType());
        assertTrue(response.getHeader("Cache-Control").contains("private"));
        assertArrayEquals(bytes(storage.load(name(path))), response.getContentAsByteArray());
    }
}
