package com.hankki.app.restaurant.service;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.hankki.app.restaurant.mapper.RestaurantPhotoMapper;
import com.hankki.app.restaurant.model.RestaurantOwnerDto;

import lombok.RequiredArgsConstructor;

/**
 * 식당 대표 사진 · 메뉴 사진 (F-26-03).
 * 사진 저장(tblUploadedImage)과 주소 저장을 한 트랜잭션에서 해서, 실패하면 사진도 함께 되돌려진다.
 * 바꾸거나 뺀 예전 사진은 같은 트랜잭션에서 지운다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RestaurantPhotoService {

	private final RestaurantPhotoMapper mapper;
	private final RestaurantPhotoStorageService storage;

	@Transactional
	public void replaceMain(RestaurantOwnerDto owner, MultipartFile photo) {
		if (photo == null || photo.isEmpty()) throw new IllegalArgumentException("올릴 사진을 골라 주세요.");
		lockFacility(owner);
		String old = mapper.findMainPhoto(owner.getFacilityId());
		String path = storage.store(photo);
		changed(mapper.updateMainPhoto(owner.getFacilityId(), path, fileName(path), owner.getMemberId()));
		storage.delete(old);	// 우리가 저장한 사진(/uploads/restaurants/)만 지운다
	}

	@Transactional
	public boolean removeMain(RestaurantOwnerDto owner) {	// 뺄 사진이 없었으면 false
		lockFacility(owner);
		String old = mapper.findMainPhoto(owner.getFacilityId());
		if (old == null) return false;
		changed(mapper.updateMainPhoto(owner.getFacilityId(), null, null, owner.getMemberId()));
		storage.delete(old);
		return true;
	}

	/** 메뉴 저장과 같은 트랜잭션에서 부른다. photo가 있으면 바꾸고, remove면 빼고, 둘 다 아니면 그대로 둔다 */
	@Transactional
	public void applyMenuPhoto(RestaurantOwnerDto owner, Long menuId, MultipartFile photo, boolean remove) {
		boolean hasPhoto = photo != null && !photo.isEmpty();
		if (!hasPhoto && !remove) return;
		if (mapper.lockMenu(owner.getRestaurantId(), menuId) == null)
			throw new IllegalStateException("이미 삭제했거나 없는 메뉴예요. 화면을 새로 열어 주세요.");
		String old = mapper.findMenuPhoto(owner.getRestaurantId(), menuId);
		String path = hasPhoto ? storage.store(photo) : null;
		if (path == null && old == null) return;
		changed(mapper.updateMenuPhoto(owner.getRestaurantId(), menuId, path, fileName(path), owner.getMemberId()));
		storage.delete(old);
	}

	/** 이용자 화면에서 부르는 사진. 공개된(사용 중인 식당 · 메뉴에 걸린) 사진만 읽는다 */
	public Resource visible(String fileName) {
		if (fileName == null || !fileName.matches("[0-9a-f]{32}\\.(jpg|png)")) return null;
		if (mapper.countVisible(RestaurantPhotoStorageService.PREFIX + fileName) == 0) return null;
		return storage.load(fileName);
	}

	private void lockFacility(RestaurantOwnerDto owner) {
		if (mapper.lockFacility(owner.getFacilityId()) == null)
			throw new IllegalStateException("식당 정보를 찾을 수 없어요. 화면을 새로 열어 주세요.");
	}

	private static String fileName(String path) {
		return path == null ? null : path.substring(path.lastIndexOf('/') + 1);
	}

	private static void changed(int rows) {
		if (rows != 1) throw new IllegalStateException("사진을 저장하지 못했어요. 화면을 새로 열어 주세요.");
	}

}
