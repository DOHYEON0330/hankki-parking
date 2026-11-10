package com.hankki.app.restaurant;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import com.hankki.app.common.mapper.UploadedImageMapper;
import com.hankki.app.common.model.UploadedImageDto;
import com.hankki.app.restaurant.mapper.RestaurantPhotoMapper;
import com.hankki.app.restaurant.model.RestaurantMenuForm;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;
import com.hankki.app.restaurant.service.RestaurantMenuService;
import com.hankki.app.restaurant.service.RestaurantPhotoService;
import com.hankki.app.restaurant.service.RestaurantPhotoStorageService;

/** 식당 대표 사진 · 메뉴 사진: 저장, 바꾸기, 빼기, 공개 범위 (F-26-03) */
class RestaurantPhotoServiceTest {

	static class Images implements UploadedImageMapper {	// tblUploadedImage 대역
		final Map<String, UploadedImageDto> rows = new HashMap<>();
		public int insertImage(UploadedImageDto image) { rows.put(image.getFilePath(), image); return 1; }
		public UploadedImageDto findImage(String filePath) { return rows.get(filePath); }
		public int deleteImage(String filePath) { return rows.remove(filePath) == null ? 0 : 1; }
	}

	static class Photos implements RestaurantPhotoMapper {	// 시설 5002 · 식당 7002 · 메뉴 1, 900만 있다
		String main;
		final Map<Long, String> menuPhotos = new HashMap<>();
		final Set<Long> menus = new HashSet<>(Set.of(1L, 900L));
		final Set<String> disabled = new HashSet<>();	// 삭제한 메뉴의 사진
		public Long lockFacility(Long facilityId) { return facilityId == 5002L ? facilityId : null; }
		public String findMainPhoto(Long facilityId) { return main; }
		public int updateMainPhoto(Long facilityId, String filePath, String fileName, Long memberId) { main = filePath; return 1; }
		public Long lockMenu(Long restaurantId, Long menuId) { return restaurantId == 7002L && menus.contains(menuId) ? menuId : null; }
		public String findMenuPhoto(Long restaurantId, Long menuId) { return menuPhotos.get(menuId); }
		public int updateMenuPhoto(Long restaurantId, Long menuId, String filePath, String fileName, Long memberId) {
			if (filePath == null) menuPhotos.remove(menuId); else menuPhotos.put(menuId, filePath);
			return 1;
		}
		public int countVisible(String filePath) {
			if (disabled.contains(filePath)) return 0;
			return filePath.equals(main) || menuPhotos.containsValue(filePath) ? 1 : 0;
		}
	}

	Images images;
	Photos mapper;
	RestaurantPhotoService service;
	RestaurantOwnerDto owner;

	static RestaurantPhotoService photos(Images images, Photos mapper) {
		try {
			String dir = Files.createTempDirectory("hankki-restaurant-photo").toString();
			return new RestaurantPhotoService(mapper, new RestaurantPhotoStorageService(images, dir));
		} catch (IOException e) {
			throw new IllegalStateException(e);
		}
	}

	static RestaurantPhotoService photos() {	// 사진을 다루지 않는 메뉴 테스트용
		return photos(new Images(), new Photos());
	}

	static MockMultipartFile png() throws IOException {
		BufferedImage image = new BufferedImage(8, 6, BufferedImage.TYPE_INT_RGB);
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		ImageIO.write(image, "png", out);
		return new MockMultipartFile("photo", "a.png", "image/png", out.toByteArray());
	}

	@BeforeEach void setUp() {
		images = new Images();
		mapper = new Photos();
		service = photos(images, mapper);
		owner = new RestaurantOwnerDto();
		owner.setMemberId(100L); owner.setFacilityId(5002L); owner.setRestaurantId(7002L);
	}

	@Test void mainPhotoIsStoredInTheSharedTableAndOldOneIsCleaned() throws IOException {
		service.replaceMain(owner, png());
		String first = mapper.main;
		assertTrue(first.matches("/uploads/restaurants/[0-9a-f]{32}\\.png"), first);
		assertTrue(images.rows.containsKey(first), "사진 내용은 tblUploadedImage에 저장된다");

		service.replaceMain(owner, png());
		assertNotEquals(first, mapper.main);
		assertFalse(images.rows.containsKey(first), "바꾼 예전 사진은 지운다");
		assertEquals(1, images.rows.size());

		assertTrue(service.removeMain(owner));
		assertNull(mapper.main);
		assertTrue(images.rows.isEmpty());
		assertFalse(service.removeMain(owner), "뺄 사진이 없으면 false");
	}

	@Test void oldSeedPathIsNotDeleted() throws IOException {
		mapper.main = "/resources/images/sample.jpg";	// 예전 자료 주소는 우리가 만든 사진이 아니다
		images.rows.put(mapper.main, new UploadedImageDto());
		service.replaceMain(owner, png());
		assertTrue(images.rows.containsKey("/resources/images/sample.jpg"));
	}

	@Test void invalidFileChangesNothing() {
		mapper.main = "/uploads/restaurants/" + "a".repeat(32) + ".jpg";
		MockMultipartFile gif = new MockMultipartFile("photo", "a.gif", "image/gif", new byte[] { 'G', 'I', 'F' });
		assertThrows(IllegalArgumentException.class, () -> service.replaceMain(owner, gif));
		MockMultipartFile fakePng = new MockMultipartFile("photo", "a.png", "image/png", new byte[] { 1, 2, 3 });
		assertThrows(IllegalArgumentException.class, () -> service.replaceMain(owner, fakePng), "PNG라고 해도 내용을 확인한다");
		assertThrows(IllegalArgumentException.class, () -> service.replaceMain(owner, null));
		assertEquals("/uploads/restaurants/" + "a".repeat(32) + ".jpg", mapper.main, "실패하면 예전 사진 그대로");
		assertTrue(images.rows.isEmpty());
	}

	@Test void otherFacilityIsRefused() throws IOException {
		owner.setFacilityId(9999L);
		assertThrows(IllegalStateException.class, () -> service.replaceMain(owner, png()));
		assertTrue(images.rows.isEmpty(), "잠금에 실패하면 사진을 저장하지 않는다");
	}

	@Test void menuPhotoReplaceRemoveAndOwnership() throws IOException {
		service.applyMenuPhoto(owner, 1L, null, false);
		assertTrue(mapper.menuPhotos.isEmpty(), "사진도 빼기도 없으면 그대로");

		service.applyMenuPhoto(owner, 1L, png(), false);
		String first = mapper.menuPhotos.get(1L);
		assertNotNull(first);
		service.applyMenuPhoto(owner, 1L, png(), true);	// 새 사진이 있으면 빼기보다 바꾸기
		assertNotEquals(first, mapper.menuPhotos.get(1L));
		assertFalse(images.rows.containsKey(first));

		service.applyMenuPhoto(owner, 1L, null, true);
		assertNull(mapper.menuPhotos.get(1L));
		assertTrue(images.rows.isEmpty());

		assertThrows(IllegalStateException.class, () -> service.applyMenuPhoto(owner, 55L, png(), false), "내 식당 메뉴가 아니면 거절");
		assertTrue(images.rows.isEmpty());
	}

	@Test void onlyVisiblePhotosAreServed() throws IOException {
		service.replaceMain(owner, png());
		String name = mapper.main.substring(RestaurantPhotoStorageService.PREFIX.length());
		assertNotNull(service.visible(name));
		assertNull(service.visible("../../etc/passwd"));
		assertNull(service.visible("b".repeat(32) + ".png"), "어디에도 걸리지 않은 사진은 보이지 않는다");
		mapper.disabled.add(mapper.main);
		assertNull(service.visible(name), "삭제한 메뉴 · 쓰지 않는 식당의 사진은 보이지 않는다");
	}

	@Test void newMenuGetsItsPhotoInTheSameSave() throws IOException {
		RestaurantMenuServiceTest.FakeMapper menus = new RestaurantMenuServiceTest.FakeMapper();
		RestaurantMenuService menuService = new RestaurantMenuService(menus, service);
		RestaurantMenuForm form = new RestaurantMenuForm();
		form.setMenuName("김치찌개"); form.setPhoto(png());
		menuService.create(owner, form);
		assertEquals(900L, menus.inserted.getMenuId());
		assertNotNull(mapper.menuPhotos.get(900L), "새 메뉴 번호에 사진이 붙는다");
	}

}
